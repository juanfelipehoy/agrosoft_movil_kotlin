import express from 'express';
import cors from 'cors';
import { migrar } from './migrate.js';
import { uploadsDir } from './upload.js';
import authRoutes from './routes/auth.js';
import cultivoRoutes from './routes/cultivos.js';
import actividadRoutes from './routes/actividades.js';
import resumenRoutes from './routes/resumen.js';
import { PAGINA_RESTABLECER } from './paginaRestablecer.js';

const app = express();
app.use(cors());
app.use(express.json({ limit: '25mb' }));

app.get('/api/salud', (_req, res) => {
  res.json({ estado: 'ok', servicio: 'AgroSoft Móvil', fecha: new Date().toISOString() });
});

app.get('/restablecer', (_req, res) => {
  res.type('html').send(PAGINA_RESTABLECER);
});

app.use('/uploads', express.static(uploadsDir, { maxAge: '7d' }));
app.use('/api/auth', authRoutes);
app.use('/api/cultivos', cultivoRoutes);
app.use('/api/actividades', actividadRoutes);
app.use('/api/resumen', resumenRoutes);

app.use((req, res) => {
  res.status(404).json({ error: `Ruta no encontrada: ${req.method} ${req.path}` });
});

app.use((error, _req, res, _next) => {
  console.error('Error API:', error);
  const status = error.status || 500;
  res.status(status).json({
    error: error.publicMessage || 'Ocurrió un error en el servidor. Intenta de nuevo.'
  });
});

const port = Number(process.env.PORT || 3000);

migrar()
  .then(() => {
    app.listen(port, '0.0.0.0', () => {
      console.log(`AgroSoft API escuchando en http://0.0.0.0:${port}`);
    });
  })
  .catch((error) => {
    console.error('No se pudo preparar la base de datos:', error.message);
    process.exit(1);
  });
