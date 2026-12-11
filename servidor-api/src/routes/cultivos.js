import { Router } from 'express';
import { query, withTransaction } from '../db.js';
import { autenticar } from '../auth.js';
import { subir, urlPublica, borrarArchivo } from '../upload.js';

const router = Router();

export function mapCultivo(row, req) {
  const foto = row.foto_url || null;
  return {
    id: row.id,
    clientUuid: row.client_uuid,
    nombre: row.nombre,
    variedad: row.variedad,
    areaHectareas: Number(row.area_hectareas || 0),
    unidad: row.unidad || 'hectáreas',
    fotoUrl: foto && /^https?:/.test(foto) ? foto : urlPublica(req, foto),
    fechaSiembra: row.fecha_siembra ? new Date(row.fecha_siembra).toISOString().slice(0, 10) : null,
    estado: row.estado,
    notas: row.notas,
    totalActividades: Number(row.total_actividades || 0),
    creadoEn: row.created_at ? new Date(row.created_at).toISOString() : null
  };
}

router.use(autenticar);

router.get('/', async (req, res, next) => {
  try {
    const { rows } = await query(
      `SELECT c.*,
              (SELECT count(*) FROM public.actividades a
                WHERE a.id_cultivo_real = c.id AND a.estado <> 'cancelada'
                  AND a.deleted_at IS NULL) AS total_actividades
         FROM public.cultivos c
        WHERE c.usuario_id = $1 AND c.deleted_at IS NULL
        ORDER BY c.created_at DESC`,
      [Number(req.usuario.sub)]
    );
    res.json(rows.map((row) => mapCultivo(row, req)));
  } catch (error) {
    next(error);
  }
});

router.post('/', async (req, res, next) => {
  try {
    const body = req.body || {};
    const nombre = String(body.nombre || '').trim();
    const clientUuid = String(body.clientUuid || '').trim();
    if (!nombre) {
      return res.status(400).json({ error: 'Escribe el nombre del cultivo.' });
    }
    if (!/^[0-9a-f-]{36}$/i.test(clientUuid)) {
      return res.status(400).json({ error: 'El identificador del cultivo no es válido.' });
    }

    const { rows: existentes } = await query(
      `SELECT * FROM public.cultivos WHERE client_uuid = $1`,
      [clientUuid]
    );
    if (existentes[0]) {
      return res.json(mapCultivo(existentes[0], req));
    }

    const { rows } = await query(
      `INSERT INTO public.cultivos
         (client_uuid, usuario_id, nombre, variedad, area_hectareas, unidad,
          foto_url, fecha_siembra, estado, notas)
       VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10)
       ON CONFLICT (client_uuid) DO UPDATE SET updated_at = now()
       RETURNING *`,
      [
        clientUuid,
        Number(req.usuario.sub),
        nombre,
        body.variedad ? String(body.variedad).trim() : null,
        Number(body.areaHectareas || 0),
        String(body.unidad || 'hectáreas'),
        body.fotoUrl || null,
        body.fechaSiembra || null,
        String(body.estado || 'creciendo'),
        body.notas ? String(body.notas).trim() : null
      ]
    );
    res.status(201).json(mapCultivo(rows[0], req));
  } catch (error) {
    next(error);
  }
});

router.patch('/:id', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const body = req.body || {};
    const { rows: actuales } = await query(
      `SELECT * FROM public.cultivos WHERE id = $1 AND usuario_id = $2 AND deleted_at IS NULL`,
      [id, Number(req.usuario.sub)]
    );
    const actual = actuales[0];
    if (!actual) {
      return res.status(404).json({ error: 'Cultivo no encontrado.' });
    }
    const { rows } = await query(
      `UPDATE public.cultivos
          SET nombre = $1, variedad = $2, area_hectareas = $3, unidad = $4,
              fecha_siembra = $5, estado = $6, notas = $7, foto_url = $8, updated_at = now()
        WHERE id = $9
        RETURNING *`,
      [
        String(body.nombre ?? actual.nombre).trim(),
        body.variedad ?? actual.variedad,
        Number(body.areaHectareas ?? actual.area_hectareas),
        String(body.unidad ?? actual.unidad),
        body.fechaSiembra ?? actual.fecha_siembra,
        String(body.estado ?? actual.estado),
        body.notas ?? actual.notas,
        body.fotoUrl ?? actual.foto_url,
        id
      ]
    );
    res.json(mapCultivo(rows[0], req));
  } catch (error) {
    next(error);
  }
});

router.delete('/:id', async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const usuarioId = Number(req.usuario.sub);

    const cultivo = await withTransaction(async (client) => {
      const { rows } = await client.query(
        `UPDATE public.cultivos
            SET deleted_at = now(), updated_at = now()
          WHERE id = $1 AND usuario_id = $2 AND deleted_at IS NULL
          RETURNING *`,
        [id, usuarioId]
      );
      const eliminado = rows[0];
      if (!eliminado) return null;

      const { rows: actividades } = await client.query(
        `UPDATE public.actividades
            SET deleted_at = now(), fecha_actualizacion = now()
          WHERE id_cultivo_real = $1 AND deleted_at IS NULL
          RETURNING id_actividad`,
        [id]
      );
      if (actividades.length > 0) {
        const ids = actividades.map((a) => a.id_actividad);
        const { rows: evidencias } = await client.query(
          `DELETE FROM public.actividades_evidencias
            WHERE id_actividad = ANY($1::int[])
            RETURNING archivo_url`,
          [ids]
        );
        evidencias.forEach((e) => borrarArchivo(e.archivo_url));
      }

      return eliminado;
    });
    if (!cultivo) {
      return res.status(404).json({ error: 'Cultivo no encontrado.' });
    }

    borrarArchivo(cultivo.foto_url);
    res.json({ ok: true });
  } catch (error) {
    next(error);
  }
});

router.post('/:id/foto', subir.single('archivo'), async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    if (!req.file) {
      return res.status(400).json({ error: 'Selecciona una foto.' });
    }
    const foto = `/uploads/${req.file.filename}`;
    const { rows } = await query(
      `UPDATE public.cultivos
          SET foto_url = $1, updated_at = now()
        WHERE id = $2 AND usuario_id = $3 AND deleted_at IS NULL
        RETURNING *`,
      [foto, id, Number(req.usuario.sub)]
    );
    if (!rows[0]) {
      return res.status(404).json({ error: 'Cultivo no encontrado.' });
    }
    res.json(mapCultivo(rows[0], req));
  } catch (error) {
    next(error);
  }
});

export default router;
