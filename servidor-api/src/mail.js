import nodemailer from 'nodemailer';

let transporter = null;

function configurado() {
  return Boolean(
    process.env.SMTP_HOST &&
    process.env.SMTP_USER &&
    process.env.SMTP_PASS
  );
}

function obtenerTransporter() {
  if (!configurado()) return null;
  if (!transporter) {
    transporter = nodemailer.createTransport({
      host: process.env.SMTP_HOST,
      port: Number(process.env.SMTP_PORT || 587),
      secure: Number(process.env.SMTP_PORT || 587) === 465,
      auth: {
        user: process.env.SMTP_USER,
        pass: process.env.SMTP_PASS
      }
    });
  }
  return transporter;
}

export function correoConfigurado() {
  return configurado();
}

export async function enviarRecuperacion({ para, nombre, enlace }) {
  const mail = obtenerTransporter();
  if (!mail) {
    const error = new Error('El servicio de correo no esta configurado.');
    error.status = 503;
    error.publicMessage = 'El envio de correos no esta configurado en el servidor. Avisa al administrador.';
    throw error;
  }
  const remitente = process.env.SMTP_FROM || process.env.SMTP_USER;
  await mail.sendMail({
    from: `"AgroSoft" <${remitente}>`,
    to: para,
    subject: 'Recupera tu contrasena de AgroSoft',
    text: [
      `Hola ${nombre},`,
      '',
      'Recibimos una solicitud para restablecer tu contrasena de AgroSoft.',
      'Abre este enlace para crear una nueva contrasena:',
      enlace,
      '',
      'El enlace vence en 30 minutos y solo puede usarse una vez.',
      'Si no pediste este cambio, ignora este correo.',
      '',
      'AgroSoft - Cuidamos tu campo'
    ].join('\n'),
    html: `
      <div style="font-family:Arial,Helvetica,sans-serif;background:#07120E;padding:32px 16px;">
        <div style="max-width:480px;margin:0 auto;background:#10221B;border-radius:20px;padding:32px;border:1px solid #244033;">
          <h1 style="color:#A7F3D0;margin:0 0 8px;font-size:24px;">AgroSoft</h1>
          <p style="color:#A3B8AC;font-size:14px;margin:0 0 24px;">Recuperacion de contrasena</p>
          <p style="color:#F3F8F5;font-size:15px;line-height:1.6;">Hola <strong>${nombre}</strong>, recibimos una solicitud para restablecer tu contrasena.</p>
          <p style="color:#A3B8AC;font-size:14px;line-height:1.6;">Pulsa el boton para crear una nueva contrasena. El enlace vence en <strong>30 minutos</strong> y solo puede usarse una vez.</p>
          <a href="${enlace}" style="display:inline-block;background:#4ADE80;color:#04140B;font-weight:bold;text-decoration:none;padding:14px 28px;border-radius:14px;margin:16px 0 24px;">Restablecer contrasena</a>
          <p style="color:#6F8779;font-size:12px;line-height:1.6;">Si el boton no funciona, copia este enlace en tu navegador:<br/><span style="color:#A7F3D0;word-break:break-all;">${enlace}</span></p>
          <p style="color:#6F8779;font-size:12px;margin-bottom:0;">Si no pediste este cambio, ignora este correo.</p>
        </div>
        <p style="text-align:center;color:#6F8779;font-size:12px;margin-top:16px;">AgroSoft - Cuidamos tu campo</p>
      </div>`
  });
}
