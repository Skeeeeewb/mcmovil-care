# Guía de defensa — EFT DSY1105 (MCmovil Care)

> Documento base para la defensa individual (15 min por integrante). Completar con evidencia real a medida que se implementen cambios.

## Estado actual (2026-12-17)

- Android: MVVM + Compose, Room local, Retrofit a backend propio + DummyJSON, cámara/galería con permisos, autenticación simple con sesión por token, pantallas de login/registro/recuperación/perfil y gestión de usuarios por rol.
- Backend: Spring Boot con autenticación simple, 4 roles (`CLIENTE`, `TECNICO`, `SUPERVISOR`, `ADMIN`), recuperación de contraseña con código temporal (`codigoDemo` en modo académico), autorización por endpoint en `AuthInterceptor`.
- Pruebas: 84 tests Android / 22 tests backend; cobertura Android 80.0% instrucciones / 56.9% ramas en el scope configurado.
- APK release firmado y verificado (v2).
- Runtime E2E con MySQL, backend y dispositivo/emulador no fue posible en el entorno de esta sesión; se dejó explícito como pendiente.

## Guion de defensa (15 minutos) — Matías Muñoz (Android)

1. **Contexto (1 min)**: MCmovil Care, problema que resuelve (seguimiento de equipos/solicitudes/atenciones).
2. **Arquitectura (2 min)**: MVVM (`ui/`, `viewmodel/`, `repository/`, `model/`), `StateFlow`, navegación Compose.
3. **Flujo Android principal (3 min)**: Inicio → Equipos → Detalle → Solicitud / Atenciones → Detalle atención; flujos de login/registro/recuperación/perfil y vistas por rol.
4. **Recursos nativos (2 min)**: cámara (solicitud) y galería (evidencia), permisos runtime y manejo de rechazo.
5. **Persistencia local + API externa (2 min)**: Room/archivos internos; Retrofit al backend propio y a DummyJSON; sesión por token en almacenamiento local.
6. **Pruebas/cobertura/APK (2 min)**: tests unitarios, JaCoCo (80.0% instrucciones), APK firmado.
7. **Demo en vivo (2 min)**: no disponible en esta sesión; usar evidencia de código y APK como respaldo.
8. **Cierre (1 min)**: qué faltaba para EFT y cómo se resolvió.

## Guion de defensa (15 minutos) — Moisés Pontigo (Backend)

1. **Contexto técnico (1 min)**: backend propio para datos del taller.
2. **Arquitectura backend (2 min)**: controller → service → repository → JPA/MySQL.
3. **Modelo de datos (2 min)**: equipos, atenciones, solicitudes, decisiones y usuarios/roles.
4. **Endpoints y CRUD (3 min)**: endpoints de equipos, atenciones, solicitudes, decisiones y auth/roles.
5. **Seguridad/roles (2 min)**: 4 roles con reglas por endpoint en `AuthInterceptor`; login/registro/recuperación/perfil.
6. **Pruebas/cobertura backend (2 min)**: 22 tests backend; cobertura registrada para registro informativo.
7. **Integración con app/BD (2 min)**: app consume backend vía Retrofit con Bearer token; persistencia en MySQL cuando esté disponible.
8. **Cierre (1 min)**: decisiones técnicas y tradeoffs.

## Preguntas probables del profesor (con respuesta base)

| Pregunta | Respuesta base (adaptar con evidencia real) | Dónde mostrar |
|---|---|---|
| ¿Dónde está el MVVM? | UI en `ui/*Screen.kt`, estado/eventos en `viewmodel/*ViewModel.kt`, datos en `repository/*`, modelos en `model/`. | `NavegacionApp.kt`, `SolicitudViewModel.kt` |
| ¿Cómo funciona un formulario? | La UI dispara `UiEvent`, ViewModel valida con `ValidacionSolicitud` y actualiza `StateFlow`; la UI solo renderiza estado. | `SolicitudScreen.kt`, `SolicitudViewModel.kt`, `ValidacionSolicitud.kt` |
| ¿Dónde validan? | Validación de negocio en `ValidacionSolicitud` (Android) y en los services/controllers del backend. | mismos archivos + servicios backend |
| ¿Qué recursos nativos usan? | Cámara para foto de solicitud y galería para evidencia. | `AndroidManifest.xml`, `SolicitudScreen.kt`, `DetalleAtencionScreen.kt` |
| ¿Qué pasa si niego permiso? | Se actualiza estado (`permisoCamaraDenegado` / `permisoGaleriaDenegado`) y se muestra mensaje. | ViewModels + pantallas |
| ¿Dónde está la persistencia local? | Room (`AppDatabase`, DAOs, Entities) y fotos en archivos internos (`FotoRepository`). | `model/AppDatabase.kt`, `repository/FotoRepository.kt` |
| ¿Dónde está la persistencia externa? | Backend Spring Boot + MySQL (`application.properties`, JPA repos). | `backend/mcmovil-api/src/main/resources/application.properties` |
| ¿Cómo consumen la API externa? | Retrofit `DummyJsonApi` en `ApiClient.kt`, repositorio y ViewModel de detalle equipo. | `ApiClient.kt`, `repository/ProductoRepository.kt` |
| ¿Cómo se diferencia local/externo/API externa? | Local: Room/archivos. Externo propio: backend Spring Boot + MySQL. Externo público: DummyJSON. | `MAPA_CODIGO.md` |
| ¿Dónde están los endpoints? | Controllers en `backend/mcmovil-api/src/main/java/com/example/mcmovilapi/web/`. | `*Controller.java` |
| ¿Cómo prueban? | JUnit/MockK/Mockito; JaCoCo para cobertura. | `build.gradle.kts`, `backend/mcmovil-api/build.gradle`, tests |
| ¿Dónde está el APK firmado? | `MCmovilCare/app/release/mcmovil-care-release.apk` y config en `app/build.gradle.kts`. | ruta APK + Gradle |
| ¿Dónde están los 4 roles? | `CLIENTE`, `TECNICO`, `SUPERVISOR`, `ADMIN`; reglas por endpoint en `AuthInterceptor.java`. | `backend/mcmovil-api/src/main/java/com/example/mcmovilapi/web/AuthInterceptor.java` |
| ¿Cómo recuperan contraseña? | Flujo académico local: el backend genera un código temporal (`codigoDemo`) y el usuario lo restablece con el nuevo código. No hay envío de correo real. | endpoints `/api/auth/recuperar` y `/api/auth/restablecer`; pantallas `RecuperarPasswordScreen` |

## Ejercicios de modificación en vivo (preparar)

> Antes de cada ejercicio: decir archivo, clase, método, cambio y cómo probar. Después: ejecutar prueba y revertir si era práctica.

### Ejercicio 1 — Cambiar validación de formulario (fácil)
- **Archivo:** `MCmovilCare/app/src/main/java/com/example/mcmovilcare/model/ValidacionSolicitud.kt`
- **Cambio:** mínimo de descripción de 10 a 15 caracteres (o texto de error).
- **Probar:** test `ValidacionSolicitudTest` / pantalla solicitud.
- **Riesgo:** bajo.

### Ejercicio 2 — Cambiar mensaje UI por estado
- **Archivo:** `MCmovilCare/app/src/main/java/com/example/mcmovilcare/ui/SolicitudScreen.kt`
- **Cambio:** texto de éxito/error.
- **Probar:** registrar solicitud.
- **Riesgo:** bajo.

### Ejercicio 3 — Cambiar regla backend
- **Archivo:** `backend/mcmovil-api/src/main/java/com/example/mcmovilapi/service/SolicitudService.java`
- **Cambio:** validar estado permitido o longitud.
- **Probar:** test de servicio / request POST.
- **Riesgo:** medio.

### Ejercicio 4 — Endpoint/DTO
- **Archivo:** `web/SolicitudController.java` o `domain/Solicitud.java`
- **Cambio:** agregar campo simple.
- **Probar:** test del endpoint o mapeo de DTO.
- **Riesgo:** medio/alto por impacto en BD y app.

### Ejercicio 5 — Permiso/recurso nativo
- **Archivo:** `SolicitudScreen.kt` / `DetalleAtencionScreen.kt`
- **Cambio:** mensaje de permiso denegado.
- **Probar:** negar permiso en emulador.
- **Riesgo:** bajo.

## Checklist antes de defender

- [x] App compila y tests pasan.
- [ ] Backend levanta y conecta a MySQL (pendiente en este entorno).
- [x] Login/registro/recuperación/perfil funcionan (código + tests).
- [x] 4 roles con permisos distintos definidos y reglas backend (`AuthInterceptor`).
- [x] CRUD desde UI para operaciones por rol.
- [ ] API externa visible en vivo (pendiente en este entorno).
- [ ] Cámara y galería probadas con permiso concedido/denegado en dispositivo.
- [x] Tests y cobertura ejecutados con evidencia.
- [x] APK firmado verifica (v2); instalación en dispositivo pendiente.
- [x] README/DOCUMENTACION/matriz/mapa/decisiones actualizados.
- [ ] Ambos integrantes saben explicar y modificar su parte y la del otro (pendiente para Moisés en esta rama).

## Nota de honestidad

Si algo no se probó en runtime, debe declararse como “no comprobado”, no como “funcional”. Evidencia completa: `docs/evidencias/C4A_VERIFICACION.md`.
