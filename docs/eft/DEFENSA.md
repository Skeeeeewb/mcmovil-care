# Guía de defensa — EFT DSY1105 (MCmovil Care)

> Documento base para la defensa individual (15 min por integrante). Completar con evidencia real a medida que se implementen cambios.

## Estado actual (diagnóstico)

- La app base funciona como proyecto EV4 (según evidencia de código/artefactos), pero **no está lista para cumplir EFT completo**.
- Brechas críticas: 4 roles, login/registro/recuperación/edición perfil, autorización backend, CRUD UI completo, cobertura 80% demostrada, verificación runtime.

## Guion de defensa (15 minutos) — Matías Muñoz (Android)

1. **Contexto (1 min)**: MCmovil Care, problema que resuelve (seguimiento de equipos/solicitudes/atenciones).
2. **Arquitectura (2 min)**: MVVM (`ui/`, `viewmodel/`, `repository/`, `model/`), `StateFlow`, navegación Compose.
3. **Flujo Android principal (3 min)**: Inicio → Equipos → Detalle → Solicitud / Atenciones → Detalle atención.
4. **Recursos nativos (2 min)**: cámara (solicitud) y galería (evidencia), permisos runtime y manejo de rechazo.
5. **Persistencia local + API externa (2 min)**: Room/archivos internos vs Retrofit backend y DummyJSON.
6. **Pruebas/cobertura/APK (2 min)**: tests unitarios, JaCoCo, APK firmado.
7. **Demo en vivo (2 min)**: crear solicitud / aceptar-rechazar / mostrar dato externo.
8. **Cierre (1 min)**: qué faltaba para EFT y cómo se resolvió (actualizar cuando se implemente).

## Guion de defensa (15 minutos) — Moisés Pontigo (Backend)

1. **Contexto técnico (1 min)**: backend propio para datos del taller.
2. **Arquitectura backend (2 min)**: controller → service → repository → JPA/MySQL.
3. **Modelo de datos (2 min)**: equipos, atenciones, solicitudes, decisiones (+ usuarios/roles cuando se implemente).
4. **Endpoints y CRUD (3 min)**: mostrar endpoints reales y validaciones.
5. **Seguridad/roles (2 min)**: cómo se autorizan roles en backend (pendiente implementar).
6. **Pruebas/cobertura backend (2 min)**: tests service y reporte.
7. **Integración con app/BD (2 min)**: request desde app, persistencia en MySQL.
8. **Cierre (1 min)**: decisiones técnicas y tradeoffs.

## Preguntas probables del profesor (con respuesta base)

| Pregunta | Respuesta base (adaptar con evidencia real) | Dónde mostrar |
|---|---|---|
| ¿Dónde está el MVVM? | UI en `ui/*Screen.kt`, estado/eventos en `viewmodel/*ViewModel.kt`, datos en `repository/*`, modelos en `model/*`. | `NavegacionApp.kt`, `SolicitudViewModel.kt` |
| ¿Cómo funciona un formulario? | La UI dispara `UiEvent`, ViewModel valida con `ValidacionSolicitud` y actualiza `StateFlow`; la UI solo renderiza estado. | `SolicitudScreen.kt`, `SolicitudViewModel.kt`, `ValidacionSolicitud.kt` |
| ¿Dónde validan? | Validación de negocio en `ValidacionSolicitud` (Android) y en `SolicitudService` (backend). | mismos archivos + `SolicitudService.java` |
| ¿Qué recursos nativos usan? | Cámara para foto de solicitud y galería para evidencia. | `AndroidManifest.xml`, `SolicitudScreen.kt`, `DetalleAtencionScreen.kt` |
| ¿Qué pasa si niego permiso? | Se actualiza estado (`permisoCamaraDenegado` / `permisoGaleriaDenegado`) y se muestra mensaje. | ViewModels + pantallas |
| ¿Dónde está la persistencia local? | Room (`AppDatabase`, DAOs, Entities) y fotos en archivos internos (`FotoRepository`). | `model/AppDatabase.kt`, `repository/FotoRepository.kt` |
| ¿Dónde está la persistencia externa? | Backend Spring Boot + MySQL (`application.properties`, JPA repos). | `backend/mcmovil-api/src/main/resources/application.properties` |
| ¿Cómo consumen la API externa? | Retrofit `DummyJsonApi` en `ApiClient.kt`, repositorio y ViewModel de detalle equipo. | `ApiClient.kt`, `ProductoRepository.kt` |
| ¿Cómo se diferencia local/externo/API externa? | Local: Room/archivos. Externo propio: microservicio MySQL. Externo público: DummyJSON. | `MAPA_CODIGO.md` |
| ¿Dónde están los endpoints? | Controllers en `backend/mcmovil-api/src/main/java/com/example/mcmovilapi/web/`. | `*Controller.java` |
| ¿Cómo prueban? | JUnit/MockK/Mockito; JaCoCo para cobertura. | `build.gradle.kts`, `build.gradle`, tests |
| ¿Dónde está el APK firmado? | `MCmovilCare/app/release/mcmovil-care-release.apk` y config en `app/build.gradle.kts`. | ruta APK + Gradle |
| ¿Dónde están los 4 roles? | **Pendiente de implementación**. | Actualizar al implementar |
| ¿Cómo recuperan contraseña? | **Pendiente de implementación**. | Actualizar al implementar |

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
- **Cambio:** agregar campo simple (solo si se aprueba y migra).
- **Riesgo:** medio/alto por impacto en BD y app.

### Ejercicio 5 — Permiso/recurso nativo
- **Archivo:** `SolicitudScreen.kt` / `DetalleAtencionScreen.kt`
- **Cambio:** mensaje de permiso denegado.
- **Probar:** negar permiso en emulador.
- **Riesgo:** bajo.

## Checklist antes de defender

- [ ] App compila y abre.
- [ ] Backend levanta y conecta a MySQL.
- [ ] Login/registro/recuperación/perfil funcionan (cuando se implementen).
- [ ] 4 roles con permisos distintos demostrables.
- [ ] CRUD desde UI demostrado.
- [ ] API externa visible.
- [ ] Cámara y galería probadas con permiso concedido/denegado.
- [ ] Tests y cobertura ejecutados con evidencia.
- [ ] APK firmado instala.
- [ ] README/DOCUMENTACION/matriz/mapa/decisiones actualizados.
- [ ] Ambos integrantes saben explicar y modificar su parte y la del otro.

## Nota de honestidad

Si algo no se probó en runtime, debe declararse como “no comprobado”, no como “funcional”.
