import { Router } from 'express';
import { query, withTransaction } from '../db.js';
import { autenticar } from '../auth.js';
import { subir, urlPublica, borrarArchivo } from '../upload.js';

const router = Router();

const TIPOS = new Set([
  'siembra', 'riego', 'fertilizacion', 'aplicacion',
  'poda', 'monitoreo', 'cosecha', 'otro'
]);

export function mapActividad(row, req) {
  const evidencias = (row.evidencias || [])
    .filter(Boolean)
    .map((e) => ({
      id: e.id,
      clientUuid: e.clientUuid,
      url: e.url && /^https?:/.test(e.url) ? e.url : urlPublica(req, e.url),
      tipo: e.tipo || 'foto',
      descripcion: e.descripcion || ''
    }));

  return {
    id: row.id_actividad,
    clientUuid: row.client_uuid,
    cultivoId: row.id_cultivo_real,
    cultivoNombre: row.cultivo_nombre || null,
    titulo: row.titulo,
    descripcion: row.descripcion || '',
    tipo: row.tipo_actividad,
    estado: row.estado,
    prioridad: row.prioridad,
    fechaProgramada: row.fecha_programada
      ? new Date(row.fecha_programada).toISOString().slice(0, 10)
      : null,
    fechaCreacion: row.fecha_creacion ? new Date(row.fecha_creacion).toISOString() : null,
    responsable: row.responsable || 'Sin responsable',
    unidad: row.unidad || null,
    detalles: row.detalles || {},
    evidencias
  };
}

const SELECT_ACTIVIDADES = `
  SELECT a.*, c.nombre AS cultivo_nombre,
         (SELECT u.nombre || ' ' || u.apellido
            FROM public.actividades_responsables ar
            JOIN public.usuarios u ON u.id = ar.id_usuario
           WHERE ar.id_actividad = a.id_actividad
           ORDER BY ar.id_actividad_responsable ASC
           LIMIT 1) AS responsable,
         COALESCE((
           SELECT json_agg(json_build_object(
                    'id', e.id_actividad_evidencia,
                    'clientUuid', e.client_uuid,
                    'url', e.archivo_url,
                    'tipo', e.tipo_evidencia,
                    'descripcion', e.descripcion) ORDER BY e.id_actividad_evidencia)
             FROM public.actividades_evidencias e
            WHERE e.id_actividad = a.id_actividad
         ), '[]'::json) AS evidencias
    FROM public.actividades a
    LEFT JOIN public.cultivos c ON c.id = a.id_cultivo_real
   WHERE (a.id_usuario_creador = $1
          OR a.id_cultivo_real IN (SELECT id FROM public.cultivos WHERE usuario_id = $1))
     AND a.deleted_at IS NULL
`;

router.use(autenticar);

router.get('/', async (req, res, next) => {
  try {
    const usuarioId = Number(req.usuario.sub);
    const limit = Math.min(Number(req.query.limit || 150), 500);
    const filtros = [];
    const valores = [usuarioId];

    if (req.query.cultivoId) {
      valores.push(Number(req.query.cultivoId));
      filtros.push(`AND a.id_cultivo_real = $${valores.length}`);
    }
    if (req.query.tipo) {
      valores.push(String(req.query.tipo));
      filtros.push(`AND a.tipo_actividad = $${valores.length}`);
    }
    if (req.query.desde) {
      valores.push(String(req.query.desde));
      filtros.push(`AND a.fecha_creacion >= $${valores.length}::date`);
    }
    valores.push(limit);

    const { rows } = await query(
      `${SELECT_ACTIVIDADES}
         ${filtros.join(' ')}
        ORDER BY a.fecha_creacion DESC, a.id_actividad DESC
        LIMIT $${valores.length}`,
      valores
    );
    res.json(rows.map((row) => mapActividad(row, req)));
  } catch (error) {
    next(error);
  }
});

router.post('/', async (req, res, next) => {
  try {
    const body = req.body || {};
    const usuarioId = Number(req.usuario.sub);
    const clientUuid = String(body.clientUuid || '').trim();
    const tipo = String(body.tipo || '').trim().toLowerCase();
    const titulo = String(body.titulo || '').trim();

    if (!/^[0-9a-f-]{36}$/i.test(clientUuid)) {
      return res.status(400).json({ error: 'El identificador de la actividad no es válido.' });
    }
    if (!TIPOS.has(tipo)) {
      return res.status(400).json({ error: 'Selecciona un tipo de actividad válido.' });
    }
    if (!titulo) {
      return res.status(400).json({ error: 'Escribe un título para la actividad.' });
    }

    const { rows: repetidas } = await query(
      `SELECT id_actividad FROM public.actividades WHERE client_uuid = $1 AND deleted_at IS NULL`,
      [clientUuid]
    );
    if (repetidas[0]) {
      const { rows } = await query(
        `${SELECT_ACTIVIDADES} AND a.id_actividad = $2`,
        [usuarioId, repetidas[0].id_actividad]
      );
      if (rows[0]) return res.json(mapActividad(rows[0], req));
    }

    let cultivoId = body.cultivoId ? Number(body.cultivoId) : null;
    if (cultivoId) {
      const { rows: propios } = await query(
        `SELECT id FROM public.cultivos WHERE id = $1 AND usuario_id = $2 AND deleted_at IS NULL`,
        [cultivoId, usuarioId]
      );
      if (!propios[0]) {
        return res.status(404).json({ error: 'El cultivo seleccionado no existe.' });
      }
    }

    const fecha = body.fechaProgramada || new Date().toISOString().slice(0, 10);
    const estado = String(body.estado || 'realizada');
    const prioridad = String(body.prioridad || 'media');
    const detalles = body.detalles && typeof body.detalles === 'object' ? body.detalles : {};

    const id = await withTransaction(async (client) => {
      const { rows } = await client.query(
        `INSERT INTO public.actividades
           (titulo, descripcion, tipo_actividad, estado, prioridad, fecha_programada,
            fecha_inicio, fecha_fin, id_cultivo_real, fecha_creacion, fecha_actualizacion,
            client_uuid, detalles, id_usuario_creador, unidad)
         VALUES ($1, $2, $3, $4, $5, $6, $6, $6, $7, now(), now(), $8, $9::jsonb, $10, $11)
         RETURNING id_actividad`,
        [
          titulo,
          String(body.descripcion || '').trim() || null,
          tipo,
          estado,
          prioridad,
          fecha,
          cultivoId,
          clientUuid,
          JSON.stringify(detalles),
          usuarioId,
          body.unidad || null
        ]
      );
      const idActividad = rows[0].id_actividad;

      await client.query(
        `INSERT INTO public.actividades_responsables
           (id_actividad, id_usuario, rol, estado_asignacion)
         VALUES ($1, $2, 'responsable', 'asignado')`,
        [idActividad, usuarioId]
      );

      await client.query(
        `INSERT INTO public.actividad_historial
           (id_actividad, accion, estado_anterior, estado_nuevo, id_usuario, observaciones)
         VALUES ($1, 'crear', NULL, $2, $3, 'Registro desde la app móvil')`,
        [idActividad, estado, usuarioId]
      );

      if (body.insumoId) {
        await client.query(
          `INSERT INTO public.actividades_insumos_uso
             ("actividadId", "insumoId", "cantidadUsada", "costoUnitarioUso", "costoTotal")
           VALUES ($1, $2, $3, 0, 0)`,
          [idActividad, Number(body.insumoId), Number(body.cantidadInsumo || 0)]
        );
      }

      return idActividad;
    });

    const { rows } = await query(
      `${SELECT_ACTIVIDADES} AND a.id_actividad = $2`,
      [usuarioId, id]
    );
    res.status(201).json(mapActividad(rows[0], req));
  } catch (error) {
    if (error.code === '23505') {
      return res.status(409).json({ error: 'Esta actividad ya fue registrada.' });
    }
    next(error);
  }
});

router.delete('/:id', async (req, res, next) => {
  try {
    const actividadId = Number(req.params.id);
    const usuarioId = Number(req.usuario.sub);

    const { rows: propias } = await query(
      `SELECT a.id_actividad
         FROM public.actividades a
         LEFT JOIN public.cultivos c ON c.id = a.id_cultivo_real
        WHERE a.id_actividad = $1 AND a.deleted_at IS NULL
          AND (a.id_usuario_creador = $2 OR c.usuario_id = $2)`,
      [actividadId, usuarioId]
    );
    if (!propias[0]) {
      return res.status(404).json({ error: 'Actividad no encontrada.' });
    }

    await withTransaction(async (client) => {
      const { rows: evidencias } = await client.query(
        `DELETE FROM public.actividades_evidencias
          WHERE id_actividad = $1
          RETURNING archivo_url`,
        [actividadId]
      );
      evidencias.forEach((e) => borrarArchivo(e.archivo_url));

      await client.query(
        `UPDATE public.actividades
            SET deleted_at = now(), fecha_actualizacion = now()
          WHERE id_actividad = $1`,
        [actividadId]
      );
    });

    res.json({ ok: true });
  } catch (error) {
    next(error);
  }
});

router.post('/:id/evidencias', subir.single('archivo'), async (req, res, next) => {
  try {
    const actividadId = Number(req.params.id);
    const usuarioId = Number(req.usuario.sub);
    if (!req.file) {
      return res.status(400).json({ error: 'Selecciona una foto.' });
    }

    const { rows: propias } = await query(
      `${SELECT_ACTIVIDADES} AND a.id_actividad = $2`,
      [usuarioId, actividadId]
    );
    if (!propias[0]) {
      return res.status(404).json({ error: 'Actividad no encontrada.' });
    }

    const clientUuid = String(req.body?.clientUuid || '').trim();
    if (clientUuid && /^[0-9a-f-]{36}$/i.test(clientUuid)) {
      const { rows: repetidas } = await query(
        `SELECT * FROM public.actividades_evidencias WHERE client_uuid = $1`,
        [clientUuid]
      );
      if (repetidas[0]) {
        return res.json({
          id: repetidas[0].id_actividad_evidencia,
          clientUuid,
          url: urlPublica(req, repetidas[0].archivo_url),
          tipo: repetidas[0].tipo_evidencia,
          descripcion: repetidas[0].descripcion || ''
        });
      }
    }

    const { rows } = await query(
      `INSERT INTO public.actividades_evidencias
         (id_actividad, tipo_evidencia, archivo_url, descripcion, fecha_registro, client_uuid)
       VALUES ($1, 'foto', $2, $3, now(), $4)
       RETURNING *`,
      [
        actividadId,
        `/uploads/${req.file.filename}`,
        String(req.body?.descripcion || '').trim() || null,
        clientUuid && /^[0-9a-f-]{36}$/i.test(clientUuid) ? clientUuid : null
      ]
    );
    const fila = rows[0];
    res.status(201).json({
      id: fila.id_actividad_evidencia,
      clientUuid: fila.client_uuid,
      url: urlPublica(req, fila.archivo_url),
      tipo: fila.tipo_evidencia,
      descripcion: fila.descripcion || ''
    });
  } catch (error) {
    next(error);
  }
});

export default router;
