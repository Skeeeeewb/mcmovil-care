# Mapa de código — MCmovil Care (diagnóstico EFT)

> Objetivo: encontrar rápido qué archivo/clase/método tocar durante la defensa.  
> Base: `C:\Users\Matiu\Documents\mcmovil-care` (rama `eft/transversal`, base `302cdd5`).  
> Estado: diagnóstico inicial (sin cambios funcionales).

## Cómo ubicar rápido en Android Studio / VS Code

- Buscar clase: `Ctrl+N` (Android Studio) / `Ctrl+P` por nombre de archivo.
- Buscar símbolo/texto: `Ctrl+Shift+F` (Android Studio) / `Ctrl+Shift+F` (VS Code).
- Navegar a función Compose: buscar `@Composable fun NombrePantalla`.
- Navegar a endpoint: buscar `@GetMapping`, `@PostMapping`, `@RequestMapping`.
- Navegar a validación: buscar `validar` o `ValidacionSolicitud`.

## Mapa de carpetas (corto)

```text
MCmovilCare/
  app/src/main/java/com/example/mcmovilcare/
    MainActivity.kt                 # punto de entrada Android/Compose
    model/                          # entidades, DTOs, Room, validaciones
    repository/                     # Retrofit/Room/fotos/datos
    ui/                             # pantallas Compose + navegación + theme
    viewmodel/                      # estado y eventos (MVVM)
  app/src/test/java/...             # pruebas unitarias Android
backend/mcmovil-api/
  src/main/java/com/example/mcmovilapi/
    domain/                         # entidades JPA
    repository/                     # repos JPA
    service/                        # reglas de negocio/validación
    web/                            # controllers REST + handler errores
  src/main/resources/               # application.properties, data.sql
  src/test/java/...                 # pruebas backend
docs/
  evidencias/                       # capturas EV4
  eft/                              # documentos de diagnóstico/defensa EFT
```

## Flujos principales (actuales)

| Funcionalidad | Ruta relativa | Clase/método | Búsqueda rápida | Flujo (UI→estado→datos→backend) | Cambio típico en defensa | Prueba rápida |
|---|---|---|---|---|---|---|
| Inicio app | `MCmovilCare/app/src/main/java/com/example/mcmovilcare/MainActivity.kt` | `MainActivity.onCreate`, `setContent { MCmovilCareTheme { NavegacionApp() } }` | `class MainActivity` | MainActivity → `NavegacionApp` → `InicioScreen` | Cambiar pantalla inicial o texto | Ejecutar app y ver pantalla inicio |
| Navegación | `.../ui/NavegacionApp.kt` | `NavegacionApp()`, objeto `Rutas` | `object Rutas` / `NavHost(` | NavHost controla rutas y pasa IDs (`equipoId`, `atencionId`) | Agregar ruta/pantalla nueva | Navegar inicio→equipos→detalle→volver |
| Listar equipos | `.../ui/EquiposScreen.kt`, `.../viewmodel/EquiposViewModel.kt`, `.../repository/EquipoRepository.kt` | `EquiposViewModel.init` carga; `EquipoRepository.observarEquipos()` | `class EquiposViewModel` | UI observa `uiState` → VM llama repo → Retrofit `McmovilApi.listarEquipos()` (`/equipos`) → backend `EquipoController.listar()` → `EquipoService.listar()` → `EquipoRepository.findAll()` → MySQL `equipos` | Agregar campo en tarjeta | Abrir “Mis equipos” |
| Detalle equipo + API externa | `.../ui/DetalleEquipoScreen.kt`, `.../viewmodel/DetalleEquipoViewModel.kt`, `.../repository/ProductoRepository.kt`, `.../repository/ApiClient.kt` | `DetalleEquipoViewModel.cargarEquipo()` / producto referencia | `DummyJsonApi` / `obtenerProducto` | UI → VM → `EquipoRepository.observarEquipo(id)` (`/equipos/{id}`) + `ProductoRepository` (`https://dummyjson.com/products/{id}`) | Cambiar producto de referencia por equipo | Abrir detalle de equipo y ver “referencia externa” |
| Solicitud de atención (formulario + validación + cámara) | `.../ui/SolicitudScreen.kt`, `.../viewmodel/SolicitudViewModel.kt`, `.../model/ValidacionSolicitud.kt`, `.../repository/SolicitudRepository.kt`, `.../repository/FotoRepository.kt` | `onEvent(Guardar)` → `guardarSolicitud()`; `ValidacionSolicitud.validarDescripcion()` | `class SolicitudViewModel` / `validarDescripcion` | UI evento → VM valida local → guarda foto en almacenamiento interno (`FotoRepository.guardar`) → repo crea DTO y llama API `POST /solicitudes` → guarda en Room (`SolicitudDao.insertar`) | Cambiar mínimo de caracteres o mensaje | Escribir texto corto/largo, probar guardar, negar permiso cámara |
| Persistencia local solicitudes | `.../model/AppDatabase.kt`, `.../model/SolicitudEntity.kt`, `.../model/SolicitudDao.kt` | `Room.databaseBuilder(...).addMigrations(MIGRATION_1_2)` | `class AppDatabase` | Repo observa `Flow` DAO → UI se actualiza con `StateFlow` | Agregar campo local (requiere migración) | Crear solicitud, cerrar app, volver a abrir |
| Listar atenciones | `.../ui/AtencionesScreen.kt`, `.../viewmodel/AtencionesViewModel.kt`, `.../repository/AtencionRepository.kt` | `AtencionesViewModel` carga atenciones | `class AtencionesViewModel` | UI → VM → `AtencionRepository` → `GET /atenciones` → `AtencionController.listar()` | Cambiar formato de tarjeta | Abrir “Mis atenciones” |
| Detalle atención + decisión + evidencia | `.../ui/DetalleAtencionScreen.kt`, `.../viewmodel/DetalleAtencionViewModel.kt`, `.../repository/DecisionCotizacionRepository.kt` | `guardarDecision()`, `ImagenSeleccionada` | `class DetalleAtencionViewModel` | UI → VM → `GET/PUT /atenciones/{id}/decision` + Room `DecisionCotizacionDao` + `FotoRepository` | Cambiar estados/etiquetas de decisión | Aceptar/rechazar, adjuntar imagen, reabrir |
| Config API backend | `.../repository/ApiClient.kt`, `MCmovilCare/app/build.gradle.kts`, `MCmovilCare/gradle.properties` | `BASE_URL = BuildConfig.BACKEND_URL` | `BACKEND_URL` / `backendUrl` | BuildConfig inyecta URL → Retrofit usa base URL + header `Ngrok-Skip-Browser-Warning` | Cambiar URL local/ngrok | Probar contra localhost o ngrok |
| Backend CRUD equipos | `backend/mcmovil-api/src/main/java/com/example/mcmovilapi/web/EquipoController.java`, `.../service/EquipoService.java`, `.../repository/EquipoRepository.java`, `.../domain/Equipo.java` | `listar/obtener/crear/actualizar/eliminar` | `class EquipoController` | Controller → Service (valida) → JPA Repository → MySQL tabla `equipos` | Agregar validación de campo | `GET/POST/PUT/DELETE /api/equipos` |
| Backend CRUD solicitudes | `.../web/SolicitudController.java`, `.../service/SolicitudService.java`, `.../domain/Solicitud.java` | `SolicitudService.validarDescripcion/Estado/Equipo` | `class SolicitudService` | Controller → Service valida equipo/descripcion/estado → JPA → MySQL `solicitudes` | Cambiar regla de estado | POST solicitud inválida y ver 400 |
| Backend decisión cotización | `.../web/DecisionController.java`, `.../service/DecisionService.java`, `.../domain/DecisionCotizacionEntity.java` | `GET/PUT /api/atenciones/{atencionId}/decision` | `class DecisionController` | UI detalle atención → Retrofit PUT → controller/service → tabla `decisiones_cotizacion` | Cambiar valores permitidos | PUT decisión y luego GET |

## Endpoints backend (actuales)

Base local: `http://localhost:8080/api` (o la URL de `backendUrl`/ngrok).

| Método | Ruta | Controller/método | Uso actual en app |
|---|---|---|---|
| GET | `/equipos` | `EquipoController.listar` | Sí |
| GET | `/equipos/{id}` | `EquipoController.obtener` | Sí |
| POST | `/equipos` | `EquipoController.crear` | No (existe en API) |
| PUT | `/equipos/{id}` | `EquipoController.actualizar` | No |
| DELETE | `/equipos/{id}` | `EquipoController.eliminar` | No |
| GET | `/atenciones` | `AtencionController.listar` | Sí |
| GET | `/atenciones/{id}` | `AtencionController.obtener` | Sí |
| GET | `/atenciones/equipo/{equipoId}` | `AtencionController.listarPorEquipo` | No visible/directo |
| POST/PUT/DELETE | `/atenciones...` | `AtencionController` | No desde UI |
| GET | `/solicitudes` | `SolicitudController.listar` | Sí (sync) |
| GET | `/solicitudes/equipo/{equipoId}` | `SolicitudController.listarPorEquipo` | API disponible |
| POST | `/solicitudes` | `SolicitudController.crear` | Sí |
| PUT/DELETE | `/solicitudes/{id}` | `SolicitudController.actualizar/eliminar` | No desde UI |
| GET/PUT | `/atenciones/{id}/decision` | `DecisionController.obtener/actualizar` | Sí |

## API externa

| API | Uso | Código | Nota defensa |
|---|---|---|---|
| DummyJSON `https://dummyjson.com/products/{id}` | Referencia visual de producto en detalle equipo | `repository/ApiClient.kt`, `repository/ProductoRepository.kt`, `DetalleEquipoViewModel.kt` | Es externa y no reemplaza datos del taller (MySQL/backend propio). |

## Pruebas y cobertura (dónde tocar)

| Tipo | Ruta | Búsqueda rápida |
|---|---|---|
| Tests Android ViewModel/Repo/Model | `MCmovilCare/app/src/test/java/com/example/mcmovilcare/` | `@Test` |
| Tests backend services | `backend/mcmovil-api/src/test/java/com/example/mcmovilapi/service/` | `@Test` |
| Config cobertura Android | `MCmovilCare/app/build.gradle.kts` | `jacocoTestReport` |
| Config cobertura backend | `backend/mcmovil-api/build.gradle` | `jacocoTestReport` |

## Brechas de mapa (lo que faltará agregar)

- Auth/roles: aún no existen clases/rutas (login, registro, recuperación, perfil).
- CRUD UI completo: faltan pantallas/acciones para crear/editar/eliminar desde app en entidades requeridas.
- Documentación de defensa por integrante: completar `docs/eft/DEFENSA.md` cuando se implementen flujos EFT.
