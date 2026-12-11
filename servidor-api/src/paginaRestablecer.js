export const PAGINA_RESTABLECER = `<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Restablecer contrasena - AgroSoft</title>
<style>
  * { margin: 0; padding: 0; box-sizing: border-box; }
  body {
    font-family: -apple-system, 'Segoe UI', Roboto, Arial, sans-serif;
    background: #07120E;
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 24px;
  }
  .card {
    background: #10221B;
    border: 1px solid #244033;
    border-radius: 24px;
    padding: 36px 28px;
    width: 100%;
    max-width: 400px;
    box-shadow: 0 20px 60px rgba(0,0,0,.5);
  }
  .logo { text-align: center; font-size: 13px; letter-spacing: 4px; color: #A7F3D0; font-weight: 600; margin-bottom: 8px; }
  h1 { text-align: center; color: #F3F8F5; font-size: 22px; margin-bottom: 6px; }
  .sub { text-align: center; color: #A3B8AC; font-size: 14px; margin-bottom: 28px; line-height: 1.5; }
  label { display: block; color: #A3B8AC; font-size: 13px; margin: 16px 0 6px; }
  input {
    width: 100%;
    background: #0C1A14;
    border: 1px solid #244033;
    border-radius: 12px;
    padding: 14px 16px;
    color: #F3F8F5;
    font-size: 16px;
    outline: none;
  }
  input:focus { border-color: #4ADE80; }
  button {
    width: 100%;
    margin-top: 24px;
    background: #4ADE80;
    color: #04140B;
    border: none;
    border-radius: 14px;
    padding: 15px;
    font-size: 16px;
    font-weight: 700;
    cursor: pointer;
  }
  button:disabled { opacity: .6; cursor: default; }
  .msg { margin-top: 18px; padding: 12px 14px; border-radius: 12px; font-size: 14px; line-height: 1.5; display: none; }
  .msg.ok { display: block; background: rgba(74,222,128,.12); color: #A7F3D0; border: 1px solid rgba(74,222,128,.3); }
  .msg.err { display: block; background: rgba(255,138,128,.12); color: #FF8A80; border: 1px solid rgba(255,138,128,.3); }
  .pie { text-align: center; color: #6F8779; font-size: 12px; margin-top: 20px; }
</style>
</head>
<body>
  <div class="card">
    <div class="logo">AGROSOFT</div>
    <h1>Restablecer contrasena</h1>
    <p class="sub">Crea una nueva contrasena para tu cuenta de AgroSoft.</p>
    <form id="form">
      <label for="pass">Nueva contrasena</label>
      <input type="password" id="pass" minlength="6" required placeholder="Minimo 6 caracteres" autocomplete="new-password">
      <label for="pass2">Confirmar contrasena</label>
      <input type="password" id="pass2" minlength="6" required placeholder="Repite la contrasena" autocomplete="new-password">
      <button type="submit" id="btn">Guardar nueva contrasena</button>
    </form>
    <div class="msg" id="msg"></div>
    <p class="pie">AgroSoft - Cuidamos tu campo</p>
  </div>
<script>
  const token = new URLSearchParams(location.search).get('token') || '';
  const form = document.getElementById('form');
  const btn = document.getElementById('btn');
  const msg = document.getElementById('msg');
  function mostrar(texto, ok) {
    msg.textContent = texto;
    msg.className = 'msg ' + (ok ? 'ok' : 'err');
  }
  if (!token) {
    form.style.display = 'none';
    mostrar('Este enlace no es valido. Pide uno nuevo desde la app AgroSoft.', false);
  }
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const p1 = document.getElementById('pass').value;
    const p2 = document.getElementById('pass2').value;
    if (p1 !== p2) { mostrar('Las contrasenas no coinciden.', false); return; }
    btn.disabled = true;
    btn.textContent = 'Guardando...';
    try {
      const r = await fetch('/api/auth/restablecer', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ token, password: p1 })
      });
      const d = await r.json().catch(() => ({}));
      if (r.ok) {
        mostrar(d.mensaje || 'Contrasena actualizada. Ya puedes iniciar sesion.', true);
        form.reset();
        form.style.display = 'none';
      } else {
        mostrar(d.error || 'No se pudo restablecer. Pide un enlace nuevo.', false);
        btn.disabled = false;
        btn.textContent = 'Guardar nueva contrasena';
      }
    } catch {
      mostrar('Error de conexion. Revisa tu internet e intenta de nuevo.', false);
      btn.disabled = false;
      btn.textContent = 'Guardar nueva contrasena';
    }
  });
</script>
</body>
</html>`;
