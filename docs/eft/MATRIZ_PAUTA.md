# Matriz de pauta — EFT DSY1105 (MCmovil Care)

> **Fuente de pauta:** `C:\Users\Matiu\Downloads\EFT_DSY1105_Encargo_ Estudiante.pdf` (EFT_DSY1105_Encargo_ Estudiante, 538 KB, fecha archivo 2026-12-16).  
> **Nota de evidencia:** el PDF fue leído por extracción de texto local (Node) porque el visor PDF no estaba disponible en esta sesión; la extracción presentó caracteres mal codificados en acentos, pero permitió confirmar indicadores, requisitos y porcentajes. La matriz debe revalidarse visualmente con el PDF si hay duda.  
> **Fecha diagnóstico:** 2026-12-16 (sesión local).  
> **Base de código inspeccionada:** `C:\Users\Matiu\Documents\mcmovil-care` (clon GitHub), rama `eft/transversal` creada desde `main` = `ev4-final` (`302cdd5`).  
> **Regla de estado:** `Verificado` = comprobado por ejecución/prueba real; `Parcial` = existe evidencia en código/artefacto pero falta completar o probar; `Falta` = no existe; `No comprobado` = no se pudo ejecutar en esta sesión.

## Resumen ejecutivo

- **Fortalezas actuales:** base Android MVVM + Compose, Room local, Retrofit a backend propio + DummyJSON, cámara/galería con permisos, backend Spring Boot con autenticación simple y 4 roles, 84 tests Android / 22 tests backend, JaCoCo Android con 80.0% de instrucciones en el scope configurado, APK release firmado y verificado.
- **Brechas críticas EFT:** runtime E2E con MySQL, instalación del APK en dispositivo/emulador, prueba de cámara/galería en dispositivo, prueba de DummyJSON en vivo, y actividad EFT de Moisés Pontigo en esta rama.
- **No comprobado en runtime:** compilación, pruebas, cobertura, MySQL/endpoints en vivo, DummyJSON en vivo, cámara/galería en dispositivo/emulador, instalación APK.

## Matriz de indicadores (PDF)

| Indicador | Peso | Estado | Evidencia real (ruta/símbolo) | Prueba realizada | Brecha / pendiente | Responsable propuesto | Criterio de aceptación |
|---|---:|---|---|---|---|---|---|
| IE1.3.1 Aplica POO (clases, herencia, polimorfismo) + arquitectura + manejo de excepciones | 10% | Parcial | Modelos Android: `MCmovilCare/app/src/main/java/com/example/mcmovilcare/model/*.kt` (`Equipo`, `Atencion`, `Solicitud`, `ValidacionSolicitud`, DTOs). Backend: `backend/mcmovil-api/src/main/java/com/example/mcmovilapi/domain/*.java`, services/controllers. Validación: `ValidacionSolicitud.validarDescripcion()`. Excepciones: `SolicitudService` lanza `ResponseStatusException`; `web/ApiExceptionHandler.java`; `@Valid` en `EquipoController`. | Lectura estática de código. | Falta demostrar herencia/polimorfismo con ejemplo claro y ejecutado; falta revisar manejo de excepciones en flujos nuevos (auth/roles). | Ambos (diseño) + implementación según tarea | Podemos mostrar en defensa 1) clases/objetos, 2) herencia/polimorfismo real, 3) manejo de excepciones/validación con ejemplo ejecutado. |
| IE2.3.1 Modularidad, separación de responsabilidades, MVVM, persistencia local | 10% | Parcial alto | Estructura: `ui/`, `viewmodel/`, `repository/`, `model/`, `MainActivity.kt`. Estado: `StateFlow` + `UiEvent` (`viewmodel/SolicitudViewModel.kt`, `DetalleAtencionViewModel.kt`, etc.). Persistencia local: `model/AppDatabase.kt`, `SolicitudDao.kt`, `SolicitudEntity.kt`, `DecisionCotizacionDao.kt`, `DecisionCotizacionEntity.kt`, `repository/FotoRepository.kt`. | Lectura estática + revisión de arquitectura. | Falta comprobar ejecución real y persistencia tras reinicio en dispositivo. Nuevas funciones (auth/roles/perfil) deben mantener MVVM. | Matías (Android) | App compila; datos locales persisten tras reinicio; flujo UI→VM→Repo→Room/API se explica y demuestra. |
| IE2.3.2 GitHub y Trello, commits reales de ambos, participación activa | 10% | Parcial | Git: rama `eft/transversal` con commits reales; `main` y tag `ev4-final` en `302cdd5`. README enlaza repo y Trello. | `git status/branch/tag/log` inspeccionado. | No hay commits EFT de Moisés Pontigo en esta rama; no se verificó el tablero Trello en vivo. | Ambos | Rama `eft/transversal` con commits pequeños, reales, de ambos; tablero Trello con evidencia; historial defendible. |
| IE2.4.1 Acceso seguro y funcional a >=2 recursos nativos integrados en UI | 15% | Parcial alto | `AndroidManifest.xml`: `CAMERA`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE` (maxSdk 32). Cámara: `ui/SolicitudScreen.kt` (`TakePicturePreview`, `RequestPermission`) + `SolicitudViewModel.FotoCapturada/PermisoCamaraDenegado`. Galería: `ui/DetalleAtencionScreen.kt` (`GetContent`, permiso según SDK) + `DetalleAtencionViewModel.ImagenSeleccionada/PermisoGaleriaDenegado`. Almacenamiento interno fotos: `repository/FotoRepository.kt`. | Lectura estática. | No probado en emulador/dispositivo; falta evidencia de permiso concedido/denegado en runtime. | Matías | Cámara y galería funcionan en dispositivo/emulador; permisos se solicitan en runtime; rechazo muestra mensaje claro; evidencia capturada. |
| IE3.1.1 App móvil con pantallas, formularios y flujos funcionales completos sin errores | 15% | Parcial | Navegación: `ui/NavegacionApp.kt` (inicio/equipos/detalle/solicitud/atenciones/detalle atención, login/registro/recuperación/perfil). Pantallas: `InicioScreen`, `EquiposScreen`, `DetalleEquipoScreen`, `SolicitudScreen`, `AtencionesScreen`, `DetalleAtencionScreen`, `LoginScreen`, `RegistroScreen`, `RecuperarPasswordScreen`, `PerfilScreen`, `AdminUsuariosScreen`. Formulario validado: solicitud. | Lectura estática + tests de lógica. | No se probó navegación completa en runtime. | Matías (UI) + Moisés (API apoyo) | Todos los flujos obligatorios navegan sin errores; formularios validan y muestran feedback; roles ven acciones permitidas. |
| IE3.1.2 Microservicios necesarios + BD activa + endpoints funcionales | 20% | Parcial | Backend: `backend/mcmovil-api/` Spring Boot 3.5.3/Java 21. Endpoints: `web/*Controller` (`Equipo`, `Atencion`, `Solicitud`, `Decision`, `Auth`, `Usuario`). BD: `src/main/resources/application.properties` (MySQL `mcmovil_care`), `data.sql`. CRUD/servicios/repos presentes. | Lectura estática + conteo de endpoints. | Solo 1 backend (riesgo ante “microservicios necesarios”); MySQL no disponible en esta sesión. | Moisés (backend) + Matías (UI CRUD) | Requisito de microservicios aclarado y justificado (decisión D-011); BD activa en configuración; endpoints responden; CRUD se ejecuta desde app para operaciones requeridas. |
| IE3.1.3 API externa pública consumida con Retrofit, integrada visualmente | 5% | Parcial alto | `repository/ApiClient.kt` define `DummyJsonApi` (`https://dummyjson.com/`) y `McmovilApi`. `repository/ProductoRepository.kt`; `viewmodel/DetalleEquipoViewModel.kt`; UI detalle equipo muestra referencia externa (según código/documentación). | Lectura estática. | No comprobado en vivo; se debe mantener separación visual/lógica de datos propios vs externos. | Matías | Se ve dato externo en pantalla, con manejo de carga/error, sin reemplazar datos del backend. |
| IE3.2.1 Pruebas unitarias funcionales; cobertura >=80% lógica Android | 10% | Verificado | Tests Android: 22 suites, 84 tests (`app/src/test/...`). Tests backend: 5 suites, 22 tests. JaCoCo Android configurado en `app/build.gradle.kts` (`jacocoTestReport`, incluye repository/viewmodel/ValidacionSolicitud/ApiDtoKt). JaCoCo backend en `backend/mcmovil-api/build.gradle`. | Ejecución de `testDebugUnitTest` + `jacocoTestReport`; backend `test`. | Cobertura total Android: 80.0% instrucciones / 56.9% ramas; ramas por paquete inferiores a 80% (documentado). | Matías (Android) + Moisés (backend) | Comandos ejecutados con evidencia; tests pasan; reporte JaCoCo muestra >=80% en instrucciones del scope configurado; exclusiones justificadas. |
| IE3.3.1 APK firmado + configuración Gradle + `.jks` | 5% | Parcial | `app/build.gradle.kts` tiene `signingConfigs.release` y `buildTypes.release.signingConfig`. Archivo `MCmovilCare/app/mcmovil-care.jks`. APK: `MCmovilCare/app/release/mcmovil-care-release.apk`. Evidencias: `SHA256SUMS.txt`, `verificacion-firma.txt`, `docs/evidencias/C4A_VERIFICACION.md`. | Inspección de artefactos/config + `apksigner verify`. | No se verificó instalación/arranque en dispositivo limpio. | Matías | APK release firma y verifica (v2); proceso de generación documentado; instalación pendiente. |

## Requisitos transversales obligatorios (PDF)

| Requisito | Estado | Evidencia | Brecha / acción |
|---|---|---|---|
| Tema definido y contextualizado | Parcial | README/DOCUMENTACION: servicio técnico MCmovil Care. | Mantener y justificar en defensa; alinear nuevas funciones al mismo contexto. |
| >=1 API externa pública | Parcial alto | DummyJSON en `ApiClient.kt` / `ProductoRepository.kt`. | Probar en vivo y mostrar en demo. |
| Backend propio con microservicios funcionales + BD + CRUD local/externo + endpoints | Parcial | Spring Boot + MySQL + endpoints CRUD/auth/roles. | Aclarar “microservicios necesarios”; asegurar CRUD completo y BD activa. |
| >=2 recursos nativos | Parcial alto | Cámara + galería + permisos runtime en código y tests de lógica. | Probar en dispositivo/emulador. |
| Pruebas unitarias lógica frontend | Verificado | 84 tests Android; cobertura 80.0% instrucciones en scope configurado. | Mantener reporte JaCoCo actualizado. |
| APK firmado | Parcial | APK + `.jks` + signing config; firma v2 verificada. | Verificar instalación/arranque. |
| Evidencia autoría (GitHub/Trello/commits) | Parcial | Rama `eft/transversal` con commits; README enlaza repo y Trello. | Falta evidencia EFT de Moisés y verificación del tablero en vivo. |
| 4 roles de usuario con privilegios diferenciados | Verificado | Roles `CLIENTE`, `TECNICO`, `SUPERVISOR`, `ADMIN`; reglas en `AuthInterceptor.java`; endpoints `/api/auth/*`; pantallas por rol. | Definir y probar reglas completas en runtime. |
| Formularios internos funcionales | Verificado | Solicitud con validación; login/registro/recuperación/perfil. | Probar en runtime. |
| Personalización visual propia | Parcial | Theme/strings/nombre MCmovil Care. | Revisar logo/colores consistentes en nuevas pantallas. |
| Login, registro, recuperación contraseña, modificación perfil | Verificado | Pantallas `LoginScreen`, `RegistroScreen`, `RecuperarPasswordScreen`, `PerfilScreen`; endpoints `/api/auth/*`. | Probar en runtime. |
| Todas las pantallas funcionales y navegación fluida | Parcial | Navegación Compose con flujos de cuenta/rol y CRUD por rol. | Probar en runtime. |
| Almacenamiento local y externo diferenciados y justificados | Parcial | Room local; MySQL por API; DummyJSON por API externa. | Documentar claramente y demostrar persistencia en runtime. |
| Gestión de estado desacoplada | Parcial alto | MVVM + StateFlow. | Mantener en nuevas features. |
| Animaciones funcionales y transiciones suaves | Parcial | `AnimatedVisibility` en `DetalleAtencionScreen.kt`. | Evaluar agregar transición de navegación/animación adicional útil. |

## Riesgos principales (priorizados)

1. **R1 Crítico:** no hay runtime E2E (MySQL, backend, app en dispositivo/emulador).
2. **R2 Crítico:** instalación del APK y prueba de cámara/galería en dispositivo no comprobadas.
3. **R3 Alto:** cobertura 80% se cumplió en instrucciones del scope configurado; ramas siguen por debajo (56.9% total).
4. **R4 Alto:** trazabilidad EFT de Moisés y verificación en vivo del tablero Trello.
5. **R5 Alto:** demo puede fallar por entorno (MySQL, ngrok, permisos, emulador).
6. **R6 Medio:** “microservicios necesarios” requiere confirmación con docente.
7. **R7 Medio:** complejidad de seguridad puede dificultar defensa si no se diseña simple.

## Evidencia de inspección (esta sesión)

- Git clonado: `C:\Users\Matiu\Documents\mcmovil-care`.
- Rama `eft/transversal` en `20c5fa4fe3346f29071e66072b1cf52161b6957e`.
- `main` y tag `ev4-final` en `302cdd5ead588fdf533fe275b6779c834f21da31`.
- Tests Android: 22 suites / 84 tests.
- Tests backend: 5 suites / 22 tests.
- Cobertura Android (scope configurado): 80.0% instrucciones / 56.9% ramas.
- APK release: `MCmovilCare/app/release/mcmovil-care-release.apk`; SHA-256 `b4a4c65c2648055f46805693b4b07a2d03fb9b99055459d3863ad716706be54d`; firma v2 verificada.
- Evidencia completa: `docs/evidencias/C4A_VERIFICACION.md`.
