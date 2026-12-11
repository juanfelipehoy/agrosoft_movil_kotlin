import jwt from 'jsonwebtoken';

const secret = () => process.env.JWT_SECRET || 'agrosoft-dev-secret';

export function crearToken(usuario) {
  return jwt.sign(
    { sub: usuario.id, correo: usuario.correo, rol: usuario.rol },
    secret(),
    { expiresIn: process.env.JWT_EXPIRES_IN || '24h' }
  );
}

export function autenticar(req, res, next) {
  const header = req.headers.authorization || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : null;
  if (!token) {
    return res.status(401).json({ error: 'Debes iniciar sesión.' });
  }
  try {
    req.usuario = jwt.verify(token, secret());
    next();
  } catch {
    res.status(401).json({ error: 'Tu sesión venció. Vuelve a iniciar sesión.' });
  }
}

export function requiereAdmin(req, res, next) {
  if (req.usuario?.rol !== 'ADMIN') {
    return res.status(403).json({ error: 'No tienes permiso para esta acción.' });
  }
  next();
}
