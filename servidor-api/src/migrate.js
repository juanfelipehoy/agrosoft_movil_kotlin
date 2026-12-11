import { query, pool } from './db.js';

const statements = [
  `ALTER TABLE public.actividades ADD COLUMN IF NOT EXISTS client_uuid uuid`,
  `ALTER TABLE public.actividades ADD COLUMN IF NOT EXISTS detalles jsonb NOT NULL DEFAULT '{}'::jsonb`,
  `ALTER TABLE public.actividades ADD COLUMN IF NOT EXISTS id_usuario_creador integer`,
  `ALTER TABLE public.actividades ADD COLUMN IF NOT EXISTS unidad character varying`,
  `ALTER TABLE public.actividades_evidencias ADD COLUMN IF NOT EXISTS client_uuid uuid`,
  `ALTER TABLE public.actividades ADD COLUMN IF NOT EXISTS deleted_at timestamp without time zone`,
  `CREATE UNIQUE INDEX IF NOT EXISTS actividades_client_uuid_key
     ON public.actividades (client_uuid) WHERE client_uuid IS NOT NULL`,
  `CREATE UNIQUE INDEX IF NOT EXISTS actividades_evidencias_client_uuid_key
     ON public.actividades_evidencias (client_uuid) WHERE client_uuid IS NOT NULL`,
  `CREATE TABLE IF NOT EXISTS public.cultivos (
     id serial PRIMARY KEY,
     client_uuid uuid NOT NULL UNIQUE,
     usuario_id integer NOT NULL REFERENCES public.usuarios(id),
     nombre character varying NOT NULL,
     variedad character varying,
     area_hectareas numeric(12,2) NOT NULL DEFAULT 0,
     unidad character varying NOT NULL DEFAULT 'hectáreas',
     foto_url text,
     fecha_siembra date,
     estado character varying NOT NULL DEFAULT 'creciendo',
     notas text,
     created_at timestamp without time zone NOT NULL DEFAULT now(),
     updated_at timestamp without time zone NOT NULL DEFAULT now(),
     deleted_at timestamp without time zone
   )`,
  `CREATE INDEX IF NOT EXISTS cultivos_usuario_idx ON public.cultivos (usuario_id)`,
  `CREATE TABLE IF NOT EXISTS public.recuperacion_password (
     id serial PRIMARY KEY,
     usuario_id integer NOT NULL REFERENCES public.usuarios(id) ON DELETE CASCADE,
     token_hash character varying(64) NOT NULL,
     expires_at timestamp without time zone NOT NULL,
     usado_at timestamp without time zone,
     created_at timestamp without time zone NOT NULL DEFAULT now()
   )`,
  `CREATE INDEX IF NOT EXISTS recuperacion_password_usuario_idx
     ON public.recuperacion_password (usuario_id)`
];

export async function migrar() {
  for (const statement of statements) {
    await query(statement);
  }
}

if (process.argv[1] && process.argv[1].endsWith('migrate.js')) {
  migrar()
    .then(() => {
      console.log('Base de datos lista para la app movil.');
      return pool.end();
    })
    .catch((error) => {
      console.error('No se pudo preparar la base de datos:', error.message);
      process.exit(1);
    });
}
