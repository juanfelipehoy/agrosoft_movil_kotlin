import multer from 'multer';
import path from 'node:path';
import fs from 'node:fs';
import crypto from 'node:crypto';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
export const uploadsDir = path.resolve(__dirname, '..', 'uploads');
fs.mkdirSync(uploadsDir, { recursive: true });

const almacenamiento = multer.diskStorage({
  destination: (_req, _file, cb) => cb(null, uploadsDir),
  filename: (_req, file, cb) => {
    const ext = path.extname(file.originalname || '').toLowerCase() || '.jpg';
    cb(null, `${crypto.randomUUID()}${ext}`);
  }
});

export const subir = multer({
  storage: almacenamiento,
  limits: { fileSize: 15 * 1024 * 1024 },
  fileFilter: (_req, file, cb) => {
    if (!/^image\//.test(file.mimetype) && !/^application\/pdf$/.test(file.mimetype)) {
      return cb(new Error('Solo se permiten fotos o archivos PDF.'));
    }
    cb(null, true);
  }
});

export function basePublica(req) {
  return (process.env.PUBLIC_URL || '').replace(/\/$/, '') ||
    `${req.protocol}://${req.get('host')}`;
}

export function urlPublica(req, archivo) {
  if (!archivo) return null;
  const nombre = path.basename(String(archivo));
  return `${basePublica(req)}/uploads/${nombre}`;
}

/** Borra físicamente un archivo subido. Ignora rutas externas o inválidas. */
export function borrarArchivo(archivo) {
  if (!archivo) return;
  const nombre = path.basename(String(archivo));
  if (!nombre || nombre === '.' || nombre === '..') return;
  fs.promises.unlink(path.join(uploadsDir, nombre)).catch(() => {});
}
