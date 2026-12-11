# AgroSoft Móvil

Aplicación Android (Kotlin Multiplatform + Compose) para gestionar cultivos y actividades de una finca, con sincronización con la API central que comparten la web y el escritorio.

## Características

- **Cultivos**: crear, editar, ver detalle y eliminar (con foto, variedad, fecha de siembra, estado y notas — formulario minimalista, sin área ni unidad).
- **Actividades**: siembra, riego, fertilización, aplicación, poda, monitoreo, cosecha y otros — con fecha/hora, prioridad, estado, detalles por tipo y evidencias fotográficas.
- **Fotos**: desde **galería o cámara** directamente en los formularios, con vista previa.
- **Eliminación completa**: cada registro se puede borrar desde su detalle con confirmación. Se elimina del teléfono **y** de la base de datos compartida (en cascada: eliminar un cultivo borra sus actividades).
- **Recuperación de contraseña**: desde el login, "Olvidaste tu contraseña?" permite cambiarla dentro de la misma app sin correo: correo registrado → verificación con el teléfono registrado (se muestra enmascarado) → nueva contraseña → ingreso automático. Endpoints: `POST /api/auth/correo-existe` y `POST /api/auth/restablecer-directo`. También existe recuperación por correo (`POST /api/auth/recuperar` + página `/restablecer`) que requiere configurar SMTP en `.env` (`SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS`, `SMTP_FROM`).
- **Offline-first**: todo funciona sin internet. Los cambios se guardan en la base local (SQLite/SQLDelight) y se sincronizan solos cuando vuelve la conexión (WorkManager cada 30 min + botón manual). Las eliminaciones offline se reintentan hasta confirmarse en el servidor.
- **Historial y resumen**: vista de actividades pasadas e indicadores del campo.
- **Tema**: modo claro/oscuro, diseño AgroSoft (verde/menta) e icono propio generado desde `icono movil/icono_agro.jpeg`.

## Arquitectura

```
composeApp/            App KMP (Android + iOS)
  commonMain/          UI Compose, dominio, repositorios, SQLDelight, Ktor client
  androidMain/         Driver SQLite, PhotoStore, WorkManager, FileProvider (cámara)
  iosMain/             Implementaciones iOS
servidor-api/          API REST (Node.js + Express + PostgreSQL)
```

- **Base de datos local**: SQLDelight (`AgroSoft.sq`) — `sync_estado` marca registros `pendiente`/`eliminado`/`synced`.
- **API**: `servidor-api` expone `/api/auth`, `/api/cultivos`, `/api/actividades`, `/api/resumen` sobre las **mismas tablas** que usan la web y el escritorio (`public.usuarios`, `cultivos`, `actividades`, `actividades_evidencias`, `actividades_responsables`). Borrado lógico con `deleted_at`.
- **Fotos**: se guardan localmente (`file://`) y se suben como evidencias al servidor (`uploads/`).

## Conexión con el servidor

- **URL fija permanente**: `https://bullhorn-blah-line.ngrok-free.dev`
  - Túnel **ngrok** con dominio estático reservado de la cuenta → `localhost:3000` del PC.
  - Funciona desde **datos móviles o cualquier WiFi**, sin cable ni configuración extra.
- En la app: login → **"Configurar servidor"** para cambiar la URL si algún día cambia.
- En el servidor: `PUBLIC_URL` en `.env` debe coincidir con la URL pública (para que las fotos se sirvan bien).

## Levantar el servidor (PC)

```bat
cd servidor-api
INICIAR.bat
```

o directo:

```bat
node iniciar.mjs
```

Levanta la API + el túnel ngrok juntos (dominio fijo, no cambia al reiniciar). También hay auto-arranque al iniciar Windows (`AgroSoftServidor.vbs` en la carpeta Startup → `INICIAR-OCULTO.bat` → `iniciar.mjs`).

Variables clave en `servidor-api/.env`:

- `DB_*` — conexión PostgreSQL (compartida con web/escritorio)
- `JWT_SECRET`, `JWT_EXPIRES_IN=30d`
- `PORT=3000`, `PUBLIC_URL=https://bullhorn-blah-line.ngrok-free.dev`
- `SMTP_*` — opcional, solo para recuperación de contraseña por correo (la recuperación principal es dentro de la app con correo + teléfono)

## Compilar e instalar en Android

```powershell
$env:JAVA_HOME = "C:\Users\juanf\.jdks\jbr-17.0.14"
.\gradlew.bat :composeApp:assembleDebug
```

APK generado: `composeApp\build\outputs\apk\debug\composeApp-debug.apk`

Instalar por USB:

```powershell
adb install -r composeApp\build\outputs\apk\debug\composeApp-debug.apk
```

## Notas

- El registro/login requiere internet la primera vez; después la sesión dura 30 días y la app es usable offline.
- La recuperación de contraseña dentro de la app requiere que el usuario tenga teléfono registrado (se puede editar en el perfil); sin teléfono, el administrador debe agregarlo en la BD.
- La columna `area`/`unidad` sigue existiendo en la BD y el API (las envía con valores por defecto) para no afectar a la web/escritorio — la app móvil ya no las muestra ni las pide.
- iOS está implementado pero requiere macOS/Xcode para compilar.
- El icono de la app se genera con `generar_iconos_arte.py` (arte en `icono movil/`).
