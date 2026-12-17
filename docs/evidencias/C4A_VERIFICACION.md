# Evidencia C4-A — 2026-12-17

## Alcance

Cierre documental y de artefactos de la rama de trabajo EFT `eft/transversal`. Se verificó lo ejecutable en este entorno y se dejó explícito lo que no pudo verificarse (sin MySQL, sin dispositivo/emulador, sin backend en vivo, sin instalación de APK).

## 1. Pruebas unitarias (Android)

Comando:

```powershell
cd "C:\Users\Matiu\Documents\mcmovil-care\MCmovilCare"
$env:ANDROID_HOME='C:\Users\Matiu\AppData\Local\Android\Sdk'
.\gradlew.bat :app:testDebugUnitTest :app:jacocoTestReport :app:assembleRelease
```

Resultado: `BUILD SUCCESSFUL`.

- Suites de tests: 22.
- Tests: 84.
- Reporte JaCoCo: `MCmovilCare/app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml`.

Cobertura JaCoCo (Android, scope configurado en `MCmovilCare/app/build.gradle.kts`):

| Área | Instrucciones | Ramas |
|---|---:|---:|
| Total | 5182 / 6462 = 80.0% | 145 / 255 = 56.9% |
| `viewmodel` | 3329 / 3873 = 85.8% | 88 / 135 = 65.2% |
| `repository` | 1734 / 2438 = 71.0% | 51 / 112 = 45.5% |
| `model` | 119 / 151 = 78.8% | 6 / 8 = 75.0% |

## 2. Pruebas unitarias (backend)

Comando:

```powershell
cd "C:\Users\Matiu\Documents\mcmovil-care\backend\mcmovil-api"
.\gradlew.bat test
```

Resultado: `BUILD SUCCESSFUL`.

- Suites de tests: 5.
- Tests: 22.
- Reporte JaCoCo: `backend/mcmovil-api/build/reports/jacoco/test/jacocoTestReport.xml`.

Cobertura JaCoCo (backend, para registro informativo):

| Métrica | Cobertura |
|---|---:|
| Instrucciones | 878 / 1987 = 44.2% |
| Ramas | 25 / 86 = 29.1% |

## 3. APK release

Comando:

```powershell
cd "C:\Users\Matiu\Documents\mcmovil-care\MCmovilCare"
$env:ANDROID_HOME='C:\Users\Matiu\AppData\Local\Android\Sdk'
.\gradlew.bat :app:assembleRelease
```

Artefacto: `MCmovilCare/app/release/mcmovil-care-release.apk`.

- Tamaño: 2,982,312 bytes.
- Fecha de generación: 2026-12-17 15:23:27.
- SHA-256: `b4a4c65c2648055f46805693b4b07a2d03fb9b99055459d3863ad716706be54d`.

Verificación de firma:

```powershell
$env:ANDROID_HOME='C:\Users\Matiu\AppData\Local\Android\Sdk'
& "$env:ANDROID_HOME\build-tools\36.0.0\apksigner.bat" verify --verbose --print-certs "MCmovilCare/app/release/mcmovil-care-release.apk"
```

Resultado: `Verifies`; esquema v2 (`v2 scheme (APK Signature Scheme v2): true`); 1 firmante; DN `CN=MCmovil Care, OU=DSY1105, O=Duoc UC, L=Santiago, ST=Region Metropolitana, C=CL`.

Archivos de verificación actualizados:

- `MCmovilCare/app/release/SHA256SUMS.txt`
- `MCmovilCare/app/release/verificacion-firma.txt`

## 4. Runtime disponible en este entorno

Se intentó comprobar el entorno de ejecución:

- MySQL: no hay proceso `mysqld`/`mysql` y no hay listener en el puerto 3306.
- Dispositivo/emulador: `adb devices` no lista dispositivos.

Consecuencia honesta:

- No se pudo ejecutar backend con MySQL.
- No se pudo hacer E2E con app + backend + MySQL.
- No se pudo instalar el APK en un dispositivo/emulador.
- No se pudo probar cámara/galería en dispositivo.
- No se pudo verificar DummyJSON en vivo desde este entorno (solo se dejó registro estático del consumidor Retrofit).
- Los datos de `codigoDemo` en recuperación de contraseña siguen siendo simulación académica local, sin envío de correo.

## 5. Git y trazabilidad

- Rama de trabajo: `eft/transversal`.
- Último commit de la rama: `20c5fa4fe3346f29071e66072b1cf52161b6957e` (`test(android): eleva cobertura de logica a 80%`).
- `main` y el tag `ev4-final` siguen en el commit base `302cdd5ead588fdf533fe275b6779c834f21da31`.
- No se hizo push.
- Commits EFT relevantes:

| Commit | Contenido |
|---|---|
| `a8325e3` | docs: diagnóstico inicial y matriz de pauta |
| `4150be8` | feat(api): autenticación base con roles y recuperación |
| `6718493` | test(api): cubre autenticación y valida solicitudes |
| `114c9f7` | feat(android): integra autenticación y sesión por token |
| `add74fa` | fix(android): maneja expiración de sesión y muestra rol |
| `129faa4` | feat(android): CRUD de equipos para roles administrativos |
| `48892d0` | feat(roles): gestión administrativa de usuarios y roles |
| `5a6a38b` | feat(android): CRUD de solicitudes por rol |
| `24839ac` | feat(android): CRUD de atenciones por rol |
| `20c5fa4` | test(android): cobertura de lógica ≥ 80% |

Autor de los commits de esta sesión: Matías Muñoz `<matias.munoz.c05@gmail.com>`.

- README enlaza el repositorio y el tablero Trello.

## 6. Documentación actualizada

- `docs/eft/MATRIZ_PAUTA.md`
- `docs/eft/DEFENSA.md`
- `docs/eft/PLAN_TRABAJO.md`
- `docs/eft/DECISIONES.md`
- Este archivo: `docs/evidencias/C4A_VERIFICACION.md`

## 7. Pendientes honestos

- Runtime E2E con MySQL, backend y app.
- Instalación del APK en dispositivo/emulador.
- Prueba de cámara y galería con permisos concedido/denegado en dispositivo.
- Prueba de DummyJSON en vivo.
- Verificación en vivo del tablero Trello (solo el enlace está documentado).
- Commits EFT de Moisés Pontigo en esta rama (no se inventó actividad).
