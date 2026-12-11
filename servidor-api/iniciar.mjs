// Levanta la API y el tunel fijo de ngrok en un solo paso.
// El dominio es fijo: se configura una sola vez en .env (PUBLIC_URL)
// y en el dominio reservado de la cuenta ngrok.
// Uso:  node iniciar.mjs        (queda corriendo; Ctrl+C para detener)
import { spawn } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const dir = path.dirname(fileURLToPath(import.meta.url));
const envFile = path.join(dir, '.env');

const env = fs.readFileSync(envFile, 'utf8');
const dominio = env.match(/^PUBLIC_URL=https:\/\/([^/\s]+)/m)?.[1];
if (!dominio) {
  console.error('Falta PUBLIC_URL en .env');
  process.exit(1);
}

console.log(`Dominio fijo: https://${dominio}`);

const configBase = process.env.LOCALAPPDATA
  ? path.join(process.env.LOCALAPPDATA, 'ngrok', 'ngrok.yml')
  : '';
const configProyecto = path.join(dir, 'ngrok.yml');
const configuracionesNgrok = [configBase, configProyecto]
  .filter(Boolean)
  .join(',');

let apagando = false;
let tunel = null;
let fallosTunel = 0;
let revisandoTunel = false;

function detenerTunel() {
  if (!tunel) return;
  try {
    tunel.kill();
  } catch {
    // El proceso ya habia terminado.
  }
  tunel = null;
}

function iniciarTunel() {
  if (apagando) return;
  console.log('Conectando tunel publico...');
  const argumentos = ['http'];
  if (configuracionesNgrok) {
    argumentos.push('--config', configuracionesNgrok);
  }
  argumentos.push(`--url=${dominio}`, '3000', '--log=stdout');
  tunel = spawn('ngrok', argumentos, { cwd: dir });

  tunel.stdout.on('data', (d) => process.stdout.write(`[ngrok] ${d}`));
  tunel.stderr.on('data', (d) => process.stderr.write(`[ngrok] ${d}`));
  tunel.on('error', (error) => {
    console.error('No se pudo iniciar ngrok:', error.message);
  });
  tunel.on('exit', (code) => {
    if (!apagando) {
      console.log(`ngrok se detuvo (codigo ${code ?? 'desconocido'}).`);
    }
  });
}

async function tunelActivo() {
  try {
    const respuesta = await fetch('http://127.0.0.1:4040/api/tunnels', {
      signal: AbortSignal.timeout(4000)
    });
    if (!respuesta.ok) return false;
    const datos = await respuesta.json();
    const urlEsperada = `https://${dominio}`;
    return Array.isArray(datos.tunnels) && datos.tunnels.some(
      (tunelActivo) => String(tunelActivo.public_url || '').replace(/\/$/, '') === urlEsperada
    );
  } catch {
    return false;
  }
}

async function revisarTunel() {
  if (apagando || revisandoTunel) return;
  revisandoTunel = true;
  try {
    if (await tunelActivo()) {
      fallosTunel = 0;
      return;
    }
    fallosTunel += 1;
    if (fallosTunel >= 3) {
      console.log('El tunel publico no esta activo. Reiniciando ngrok...');
      detenerTunel();
      fallosTunel = 0;
      iniciarTunel();
    }
  } finally {
    revisandoTunel = false;
  }
}

iniciarTunel();
const supervisor = setInterval(() => {
  void revisarTunel();
}, 10_000);

// API
const api = spawn(process.execPath, ['src/index.js'], {
  cwd: dir,
  stdio: 'inherit',
  env: process.env
});

function apagar() {
  if (apagando) return;
  apagando = true;
  clearInterval(supervisor);
  api.kill();
  detenerTunel();
  process.exit(0);
}
process.on('SIGINT', apagar);
process.on('SIGTERM', apagar);
api.on('exit', (code) => {
  console.log(`La API se detuvo (codigo ${code}). Cerrando tunel.`);
  apagar();
});
