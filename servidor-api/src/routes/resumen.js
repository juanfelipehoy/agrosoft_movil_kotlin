import { Router } from 'express';
import { query } from '../db.js';
import { autenticar } from '../auth.js';
import { mapActividad } from './actividades.js';

const router = Router();
router.use(autenticar);

router.get('/', async (req, res, next) => {
  try {
    const usuarioId = Number(req.usuario.sub);

    const [cultivos, actividades, porTipo, recientes] = await Promise.all([
      query(
        `SELECT count(*)::int AS activos,
                COALESCE(sum(area_hectareas), 0)::float AS area
           FROM public.cultivos
          WHERE usuario_id = $1 AND deleted_at IS NULL AND estado <> 'cosechado'`,
        [usuarioId]
      ),
      query(
        `SELECT
           count(*) FILTER (WHERE fecha_creacion >= date_trunc('month', now()))::int AS mes,
           count(*) FILTER (WHERE estado = 'pendiente')::int AS pendientes,
           count(*) FILTER (WHERE fecha_creacion >= now() - interval '7 days')::int AS semana
         FROM public.actividades a
        WHERE (a.id_usuario_creador = $1
           OR a.id_cultivo_real IN (SELECT id FROM public.cultivos WHERE usuario_id = $1))
          AND a.deleted_at IS NULL`,
        [usuarioId]
      ),
      query(
        `SELECT tipo_actividad AS tipo, count(*)::int AS total
           FROM public.actividades a
          WHERE (a.id_usuario_creador = $1
                 OR a.id_cultivo_real IN (SELECT id FROM public.cultivos WHERE usuario_id = $1))
            AND a.deleted_at IS NULL
            AND fecha_creacion >= now() - interval '90 days'
          GROUP BY tipo_actividad
          ORDER BY total DESC`,
        [usuarioId]
      ),
      query(
        `SELECT a.*, c.nombre AS cultivo_nombre,
                (SELECT u.nombre || ' ' || u.apellido
                   FROM public.actividades_responsables ar
                   JOIN public.usuarios u ON u.id = ar.id_usuario
                  WHERE ar.id_actividad = a.id_actividad
                  LIMIT 1) AS responsable,
                '[]'::json AS evidencias
           FROM public.actividades a
           LEFT JOIN public.cultivos c ON c.id = a.id_cultivo_real
          WHERE (a.id_usuario_creador = $1
                 OR a.id_cultivo_real IN (SELECT id FROM public.cultivos WHERE usuario_id = $1))
            AND a.deleted_at IS NULL
          ORDER BY a.fecha_creacion DESC
          LIMIT 4`,
        [usuarioId]
      )
    ]);

    res.json({
      cultivosActivos: cultivos.rows[0]?.activos || 0,
      areaTotal: Number(cultivos.rows[0]?.area || 0),
      actividadesMes: actividades.rows[0]?.mes || 0,
      pendientes: actividades.rows[0]?.pendientes || 0,
      actividadesSemana: actividades.rows[0]?.semana || 0,
      porTipo: porTipo.rows,
      recientes: recientes.rows.map((row) => mapActividad(row, req))
    });
  } catch (error) {
    next(error);
  }
});

export default router;
