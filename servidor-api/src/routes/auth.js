import { Router } from 'express';
import bcrypt from 'bcryptjs';
import crypto from 'node:crypto';
import { query, withTransaction } from '../db.js';
import { autenticar, crearToken } from '../auth.js';
import { basePublica } from '../upload.js';
import { correoConfigurado, enviarRecuperacion } from '../mail.js';

const router = Router();

export function mapUsuario(row) {
  return {
    id: row.id,
    nombre: row.nombre,
    apellido: row.apellido,
    nombreCompleto: `${row.nombre} ${row.apellido}`.trim(),
    correo: row.correo,
    telefono: row.telefono === '-' ? '' : row.telefono,
    rol: row.rol || 'USER',
    avatarUrl: row.avatarUrl || null
  };
}

async function buscarUsuarioPorId(id) {
  const { rows } = await query(
    `SELECT u.*, r.nombre AS rol
       FROM public.usuarios u
       LEFT JOIN public.roles r ON r.id = u."rolId"
      WHERE u.id = $1 AND u.deleted_at IS NULL`,
    [id]
  );
  return rows[0] || null;
}

router.post('/login', async (req, res, next) => {
  try {
    const correo = String(req.body?.correo || '').trim().toLowerCase();
    const password = String(req.body?.password || '');
    if (!correo || !password) {
      return res.status(400).json({ error: 'Escribe tu correo y contraseña.' });
    }
    const { rows } = await query(
      `SELECT u.*, r.nombre AS rol
         FROM public.usuarios u
         LEFT JOIN public.roles r ON r.id = u."rolId"
        WHERE lower(u.correo) = $1 AND u.deleted_at IS NULL
        LIMIT 1`,
      [correo]
    );
    const usuario = rows[0];
    if (!usuario) {
      return res.status(401).json({ error: 'El correo o la contraseña no son correctos.' });
    }
    if (String(usuario.estado).toUpperCase() !== 'ACTIVO') {
      return res.status(403).json({ error: 'Tu cuenta está inactiva. Contacta al administrador.' });
    }
    const valida = await bcrypt.compare(password, usuario.passwordHash || '');
    if (!valida) {
      return res.status(401).json({ error: 'El correo o la contraseña no son correctos.' });
    }
    await query(`UPDATE public.usuarios SET "lastLoginAt" = now() WHERE id = $1`, [usuario.id]);
    const perfil = mapUsuario(usuario);
    res.json({ token: crearToken(perfil), usuario: perfil });
  } catch (error) {
    next(error);
  }
});

router.post('/registro', async (req, res, next) => {
  try {
    const nombre = String(req.body?.nombre || '').trim();
    const apellido = String(req.body?.apellido || '').trim();
    const correo = String(req.body?.correo || '').trim().toLowerCase();
    const telefono = String(req.body?.telefono || '-').trim() || '-';
    const password = String(req.body?.password || '');

    if (!nombre || !apellido || !correo || !password) {
      return res.status(400).json({ error: 'Completa tu nombre, correo y contraseña.' });
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)) {
      return res.status(400).json({ error: 'Escribe un correo válido.' });
    }
    if (password.length < 6) {
      return res.status(400).json({ error: 'La contraseña debe tener al menos 6 caracteres.' });
    }

    const { rows: existentes } = await query(
      `SELECT id FROM public.usuarios WHERE lower(correo) = $1 AND deleted_at IS NULL`,
      [correo]
    );
    if (existentes.length > 0) {
      return res.status(409).json({ error: 'Ese correo ya está registrado. Inicia sesión.' });
    }

    const hash = await bcrypt.hash(password, 10);
    const { rows } = await query(
      `INSERT INTO public.usuarios
         (nombre, apellido, identificacion, "idFicha", "programaFormacionId", telefono,
          correo, "passwordHash", "emailVerifiedAt", estado, "rolId", created_at, updated_at)
       VALUES ($1, $2, 'PENDIENTE', 'PENDIENTE', 0, $3, $4, $5, now(), 'ACTIVO', 2, now(), now())
       RETURNING *`,
      [nombre, apellido, telefono, correo, hash]
    );
    const perfil = mapUsuario({ ...rows[0], rol: 'USER' });
    res.status(201).json({ token: crearToken(perfil), usuario: perfil });
  } catch (error) {
    next(error);
  }
});

router.post('/recuperar', async (req, res, next) => {
  try {
    const correo = String(req.body?.correo || '').trim().toLowerCase();
    const respuestaGenerica = {
      mensaje: 'Si el correo esta registrado, te enviamos un enlace para restablecer tu contrasena.'
    };
    if (!correo || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)) {
      return res.status(400).json({ error: 'Escribe un correo valido.' });
    }
    if (!correoConfigurado()) {
      return res.status(503).json({
        error: 'El envio de correos no esta configurado en el servidor. Avisa al administrador.'
      });
    }

    const { rows } = await query(
      `SELECT id, nombre, correo FROM public.usuarios
        WHERE lower(correo) = $1 AND deleted_at IS NULL AND estado = 'ACTIVO'
        LIMIT 1`,
      [correo]
    );
    const usuario = rows[0];
    if (usuario) {
      const token = crypto.randomBytes(32).toString('hex');
      const tokenHash = crypto.createHash('sha256').update(token).digest('hex');
      await query(
        `INSERT INTO public.recuperacion_password (usuario_id, token_hash, expires_at)
         VALUES ($1, $2, now() + interval '30 minutes')`,
        [usuario.id, tokenHash]
      );
      const enlace = `${basePublica(req)}/restablecer?token=${token}`;
      await enviarRecuperacion({
        para: usuario.correo,
        nombre: usuario.nombre,
        enlace
      });
    }
    res.json(respuestaGenerica);
  } catch (error) {
    next(error);
  }
});

function soloDigitos(texto) {
  return String(texto || '').replace(/\D/g, '');
}

function telefonoEnmascarado(telefono) {
  const digitos = soloDigitos(telefono);
  if (!digitos) return '';
  if (digitos.length <= 4) return '*'.repeat(digitos.length);
  return '*'.repeat(Math.min(digitos.length - 4, 8)) + digitos.slice(-4);
}

router.post('/correo-existe', async (req, res, next) => {
  try {
    const correo = String(req.body?.correo || '').trim().toLowerCase();
    const telefono = String(req.body?.telefono || '').trim();
    if (!correo) {
      return res.status(400).json({ error: 'Escribe un correo.' });
    }
    const { rows } = await query(
      `SELECT telefono FROM public.usuarios
        WHERE lower(correo) = $1 AND deleted_at IS NULL AND estado = 'ACTIVO'
        LIMIT 1`,
      [correo]
    );
    const usuario = rows[0];
    const respuesta = {
      existe: Boolean(usuario),
      telefono: usuario ? telefonoEnmascarado(usuario.telefono) : ''
    };
    if (usuario && telefono) {
      const registrado = soloDigitos(usuario.telefono);
      respuesta.telefonoValido = registrado.length > 0 && registrado === soloDigitos(telefono);
    }
    res.json(respuesta);
  } catch (error) {
    next(error);
  }
});

router.post('/restablecer-directo', async (req, res, next) => {
  try {
    const correo = String(req.body?.correo || '').trim().toLowerCase();
    const telefono = String(req.body?.telefono || '').trim();
    const password = String(req.body?.password || '');
    if (!correo || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)) {
      return res.status(400).json({ error: 'Escribe un correo valido.' });
    }
    if (!telefono) {
      return res.status(400).json({ error: 'Escribe el telefono registrado en tu cuenta.' });
    }
    if (password.length < 6) {
      return res.status(400).json({ error: 'La contrasena debe tener al menos 6 caracteres.' });
    }
    const { rows } = await query(
      `SELECT u.*, r.nombre AS rol
         FROM public.usuarios u
         LEFT JOIN public.roles r ON r.id = u."rolId"
        WHERE lower(u.correo) = $1 AND u.deleted_at IS NULL
        LIMIT 1`,
      [correo]
    );
    const usuario = rows[0];
    if (!usuario) {
      return res.status(404).json({ error: 'No encontramos una cuenta con ese correo.' });
    }
    if (String(usuario.estado).toUpperCase() !== 'ACTIVO') {
      return res.status(403).json({ error: 'Tu cuenta esta inactiva. Contacta al administrador.' });
    }
    const registrado = soloDigitos(usuario.telefono);
    if (!registrado) {
      return res.status(400).json({
        error: 'Tu cuenta no tiene telefono registrado. Pide a tu administrador que lo agregue.'
      });
    }
    if (registrado !== soloDigitos(telefono)) {
      return res.status(403).json({ error: 'El telefono no coincide con el registrado.' });
    }
    const hash = await bcrypt.hash(password, 10);
    await query(
      `UPDATE public.usuarios SET "passwordHash" = $1, updated_at = now() WHERE id = $2`,
      [hash, usuario.id]
    );
    const perfil = mapUsuario(usuario);
    res.json({ token: crearToken(perfil), usuario: perfil });
  } catch (error) {
    next(error);
  }
});

router.post('/restablecer', async (req, res, next) => {
  try {
    const token = String(req.body?.token || '').trim();
    const password = String(req.body?.password || '');
    if (!token || password.length < 6) {
      return res.status(400).json({ error: 'El enlace no es valido o la contrasena es muy corta.' });
    }
    const tokenHash = crypto.createHash('sha256').update(token).digest('hex');
    const { rows } = await query(
      `SELECT id, usuario_id FROM public.recuperacion_password
        WHERE token_hash = $1 AND usado_at IS NULL AND expires_at > now()
        LIMIT 1`,
      [tokenHash]
    );
    const recuperacion = rows[0];
    if (!recuperacion) {
      return res.status(400).json({
        error: 'El enlace vencio o ya fue utilizado. Pide uno nuevo desde la app.'
      });
    }
    const hash = await bcrypt.hash(password, 10);
    await withTransaction(async (client) => {
      await client.query(
        `UPDATE public.usuarios SET "passwordHash" = $1, updated_at = now() WHERE id = $2`,
        [hash, recuperacion.usuario_id]
      );
      await client.query(
        `UPDATE public.recuperacion_password SET usado_at = now() WHERE usuario_id = $1`,
        [recuperacion.usuario_id]
      );
    });
    res.json({ mensaje: 'Tu contrasena fue actualizada. Ya puedes iniciar sesion.' });
  } catch (error) {
    next(error);
  }
});

router.get('/me', autenticar, async (req, res, next) => {
  try {
    const usuario = await buscarUsuarioPorId(Number(req.usuario.sub));
    if (!usuario) {
      return res.status(401).json({ error: 'Tu cuenta ya no está disponible.' });
    }
    res.json(mapUsuario(usuario));
  } catch (error) {
    next(error);
  }
});

router.patch('/me', autenticar, async (req, res, next) => {
  try {
    const id = Number(req.usuario.sub);
    const actual = await buscarUsuarioPorId(id);
    if (!actual) {
      return res.status(404).json({ error: 'Usuario no encontrado.' });
    }
    const nombre = String(req.body?.nombre ?? actual.nombre).trim();
    const apellido = String(req.body?.apellido ?? actual.apellido).trim();
    const telefono = String(req.body?.telefono ?? actual.telefono).trim() || '-';
    const avatarUrl = req.body?.avatarUrl ?? actual.avatarUrl;
    if (!nombre || !apellido) {
      return res.status(400).json({ error: 'El nombre y el apellido son obligatorios.' });
    }
    const { rows } = await query(
      `UPDATE public.usuarios
          SET nombre = $1, apellido = $2, telefono = $3, "avatarUrl" = $4, updated_at = now()
        WHERE id = $5
        RETURNING *`,
      [nombre, apellido, telefono, avatarUrl, id]
    );
    res.json(mapUsuario({ ...rows[0], rol: actual.rol }));
  } catch (error) {
    next(error);
  }
});

export default router;
