# Alertas UTEZ — Proyecto Integrador

App Android (Kotlin + Jetpack Compose + MVVM) para reportar situaciones en el campus con **foto (cámara)** y **ubicación (GPS)**, que se muestran en un mapa para todos. Backend propio: **API REST en Kotlin + Oracle** (sin Firebase).

```
IntegradoraHugo/
├─ app/                       App Android
│  └─ src/main/java/mx/edu/utez/integradorahugo/
│     ├─ model/               Reporte, NuevoReporte, Usuario
│     ├─ network/             Retrofitapi + object Service (como ArriolaDiaz)
│     ├─ repository/          ReporteRepository
│     ├─ viewmodel/           ReporteViewModel (uno solo)
│     ├─ ui/screens, ui/theme, ui/components (solo el modal ConfirmarDialog)
│     └─ navigation/          AppNavigation
└─ backend/                   API REST (Kotlin + HttpServer de Java + Gson + driver JDBC de Oracle)
   ├─ src/main/kotlin/Main.kt
   ├─ src/main/resources/schema.sql
   └─ Dockerfile
```

## 1. Base de datos (Oracle Cloud, Autonomous Database Always Free)
1. Crea una cuenta en https://cloud.oracle.com (pide tarjeta solo para verificar; lo Always Free no cobra).
2. Menú → Oracle Database → **Autonomous Database** → **Create**:
   - Tipo: *Transaction Processing*, marca **Always Free**.
   - Pon una contraseña para el usuario **ADMIN** (guárdala).
   - Acceso de red: **Secure access from allowed IPs** y agrega `0.0.0.0/0`
     (Render no tiene una IP fija; para el proyecto escolar está bien).
   - **Mutual TLS (mTLS) authentication: desmarcado** (así no hace falta el archivo *wallet*).
3. En la base creada → **Database connection** → tipo **TLS** → copia la cadena de **..._low**.
   Tu `DB_URL` es esa cadena con `jdbc:oracle:thin:@` adelante:
   `jdbc:oracle:thin:@(description=(retry_count=20)(retry_delay=3)(address=(protocol=tcps)(port=1521)(host=adb....oraclecloud.com))(connect_data=(service_name=..._low.adb.oraclecloud.com))(security=(ssl_server_dn_match=yes)))`
4. `DB_USER=ADMIN` y `DB_PASSWORD` = la contraseña del paso 2.
5. No hace falta crear tablas: el servidor ejecuta `schema.sql` al arrancar.

## 2. API REST (Render, gratis)
1. Sube el repositorio a GitHub.
2. En https://render.com: **New → Web Service →** tu repo, **Root Directory:** `backend`, **Runtime:** Docker.
3. Variables de entorno: `DB_URL`, `DB_USER`, `DB_PASSWORD` (Render pone `PORT` solo).
4. Al terminar tendrás una URL como `https://alertas-api.onrender.com/`.
   El plan gratis "se duerme": la primera petición tarda unos 50 s.

Probar el backend desde tu PC (contra la base de Oracle Cloud):
```bash
cd backend
DB_URL="jdbc:oracle:thin:@(description=...)" DB_USER=ADMIN DB_PASSWORD=... ./gradlew run
```

### Endpoints
| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/reportes` | Lista para el mapa (sin foto) |
| GET | `/reportes/{id}` | Detalle |
| GET | `/reportes/{id}/foto` | La imagen JPEG |
| POST | `/reportes` | Crea un reporte (JSON con `foto` en Base64) |
| PATCH | `/reportes/{id}/estado` | Cambia el estado (`Recibido`, `En revisión`, `Resuelto`) |
| POST | `/usuarios` | Registra (o recupera por correo) un usuario |
| GET | `/usuarios/{id}/reportes` | Reportes de un usuario |

Cambiar el estado de un reporte para la demo:
```bash
curl -X PATCH https://TU-API/reportes/1/estado -H "Content-Type: application/json" -d "{\"estado\":\"En revisión\"}"
```

## 3. Configurar la app
1. En `app/src/main/java/.../network/Retrofitapi.kt` cambia `URL` por la de tu API (termina en `/`).
2. Agrega a `local.properties` (no se sube a git): `MAPS_API_KEY=tu_api_key`
   (en Google Cloud debe tener habilitado **Maps SDK for Android**).

## 4. Publicar (APK + AAB en GitHub Releases)
La firma de release ya está configurada (`keystore.properties` + `keystore/alertas-release.jks`, ambos fuera de git).
**Respalda esos dos archivos**: sin ellos no podrás firmar actualizaciones.

```bash
./gradlew assembleRelease bundleRelease
# app/build/outputs/apk/release/app-release.apk
# app/build/outputs/bundle/release/app-release.aab
gh release create v1.0 app/build/outputs/apk/release/app-release.apk app/build/outputs/bundle/release/app-release.aab --title "v1.0" --notes "Primera versión"
```
Antes de cada nueva versión sube `versionCode` y `versionName` en `app/build.gradle.kts`.
