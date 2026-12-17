# Matriz de pauta — EFT DSY1105 (MCmovil Care)

> **Fuente de pauta:** `C:\Users\Matiu\Downloads\EFT_DSY1105_Encargo_ Estudiante.pdf` (EFT_DSY1105_Encargo_ Estudiante, 538 KB, fecha archivo 2026-12-16).  
> **Nota de evidencia:** el PDF fue leído por extracción de texto local (Node) porque el visor PDF no estaba disponible en esta sesión; la extracción presentó caracteres mal codificados en acentos, pero permitió confirmar indicadores, requisitos y porcentajes. La matriz debe revalidarse visualmente con el PDF si hay duda.  
> **Fecha diagnóstico:** 2026-12-16 (sesión local).  
> **Base de código inspeccionada:** `C:\Users\Matiu\Documents\mcmovil-care` (clon GitHub), rama `eft/transversal` creada desde `main` = `ev4-final` (`302cdd5`).  
> **Regla de estado:** `Verificado` = comprobado por ejecución/prueba real; `Parcial` = existe evidencia en código/artefacto pero falta completar o probar; `Falta` = no existe; `No comprobado` = no se pudo ejecutar en esta sesión.

## Resumen ejecutivo

- **Fortalezas actuales:** base Android MVVM + Compose, Room local, Retrofit a backend propio + DummyJSON, cámara/galería con permisos, backend Spring Boot CRUD con MySQL, 52 tests Android / 14 backend detectados, APK firmado y keystore presentes.
- **Brechas críticas EFT:** 4 roles con privilegios diferenciados, login/registro/recuperación de contraseña/modificación de perfil, autorización en backend, CRUD completo desde UI, evidencia de cobertura real >=80% lógica Android, evidencia de ejecución end-to-end, y trazabilidad de trabajo EFT (commits/plan/Trello) de ambos integrantes.
- **No comprobado en runtime:** compilación, pruebas, cobertura, MySQL/endpoints en vivo, DummyJSON en vivo, cámara/galería en dispositivo/emulador, instalación APK.

## Matriz de indicadores (PDF)

| Indicador | Peso | Estado | Evidencia real (ruta/símbolo) | Prueba realizada | Brecha / pendiente | Responsable propuesto | Criterio de aceptación |
|---|---:|---|---|---|---|---|---|
| IE1.3.1 Aplica POO (clases, herencia, polimorfismo) + arquitectura + manejo de excepciones | 10% | Parcial | Modelos Android: `MCmovilCare/app/src/main/java/com/example/mcmovilcare/model/*.kt` (`Equipo`, `Atencion`, `Solicitud`, `ValidacionSolicitud`, DTOs). Backend: `backend/mcmovil-api/src/main/java/com/example/mcmovilapi/domain/*.java`, services/controllers. Validación: `ValidacionSolicitud.validarDescripcion()`. Excepciones: `SolicitudService` lanza `ResponseStatusException`; `web/ApiExceptionHandler.java`; `@Valid` en `EquipoController`. | Lectura estática de código. | Falta demostrar herencia/polimorfismo con ejemplo claro y defendible (sin forzarlo artificialmente). Falta revisar manejo de excepciones en flujos nuevos (auth/roles). | Ambos (diseño) + implementación según tarea | Podemos mostrar en defensa 1) clases/objetos, 2) herencia/polimorfismo real, 3) manejo de excepciones/validación con ejemplo ejecutado. |
| IE2.3.1 Modularidad, separación de responsabilidades, MVVM, persistencia local | 10% | Parcial alto | Estructura: `ui/`, `viewmodel/`, `repository/`, `model/`, `MainActivity.kt`. Estado: `StateFlow` + `UiEvent` (`viewmodel/SolicitudViewModel.kt`, `DetalleAtencionViewModel.kt`, etc.). Persistencia local: `model/AppDatabase.kt`, `SolicitudDao.kt`, `SolicitudEntity.kt`, `DecisionCotizacionDao.kt`, `DecisionCotizacionEntity.kt`, `repository/FotoRepository.kt`. | Lectura estática + revisión de arquitectura. | Falta comprobar ejecución real y persistencia tras reinicio. Nuevas funciones (auth/roles/perfil) deben mantener MVVM. | Matías (Android) | App compila; datos locales persisten tras reinicio; flujo UI→VM→Repo→Room/API se explica y demuestra. |
| IE2.3.2 GitHub y Trello, commits reales de ambos, participación activa | 10% | Parcial / No comprobado | Git: repo clonado, `main`=`ev4-final`=`302cdd5`. Historial muestra commits de Matías y Moisés (oct-nov 2026). README enlaza repo y Trello. | `git status/branch/tag/log` inspeccionado. | No hay rama EFT previa ni commits EFT del 15-16 dic 2026. Trello no verificado. Falta planificar/registrar trabajo real EFT de ambos. | Ambos | Rama `eft/transversal` con commits pequeños, reales, de ambos; tablero Trello con evidencia; historial defendible. |
| IE2.4.1 Acceso seguro y funcional a >=2 recursos nativos integrados en UI | 15% | Parcial alto | `AndroidManifest.xml`: `CAMERA`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE` (maxSdk 32). Cámara: `ui/SolicitudScreen.kt` (`TakePicturePreview`, `RequestPermission`) + `SolicitudViewModel.FotoCapturada/PermisoCamaraDenegado`. Galería: `ui/DetalleAtencionScreen.kt` (`GetContent`, permiso según SDK) + `DetalleAtencionViewModel.ImagenSeleccionada/PermisoGaleriaDenegado`. Almacenamiento interno fotos: `repository/FotoRepository.kt`. | Lectura estática. | No probado en emulador/dispositivo. Falta evidencia de permiso concedido/denegado en runtime. | Matías | Cámara y galería funcionan en dispositivo/emulador; permisos se solicitan en runtime; rechazo muestra mensaje claro; evidencia capturada. |
| IE3.1.1 App móvil con pantallas, formularios y flujos funcionales completos sin errores | 15% | Parcial | Navegación: `ui/NavegacionApp.kt` (inicio/equipos/detalle/solicitud/atenciones/detalle atención). Pantallas: `InicioScreen`, `EquiposScreen`, `DetalleEquipoScreen`, `SolicitudScreen`, `AtencionesScreen`, `DetalleAtencionScreen`. Formulario validado: solicitud. | Lectura estática. | Faltan pantallas/flujo de login, registro, recuperación de contraseña, edición perfil y vistas por rol. No se probó navegación completa en runtime. | Matías (UI) + Moisés (API apoyo) | Todos los flujos obligatorios navegan sin errores; formularios validan y muestran feedback; roles ven acciones permitidas. |
| IE3.1.2 Microservicios necesarios + BD activa + endpoints funcionales | 20% | Parcial | Backend: `backend/mcmovil-api/` Spring Boot 3.5.3/Java 21. Endpoints: `web/*Controller` (`Equipo`, `Atencion`, `Solicitud`, `Decision`). BD: `src/main/resources/application.properties` (MySQL `mcmovil_care`), `data.sql`. CRUD/servicios/repos presentes. | Lectura estática + conteo de endpoints. | Solo 1 backend (riesgo ante “microservicios necesarios”). CRUD desde UI incompleto para todas las entidades/acciones. Falta BD activa y pruebas en vivo. Falta auth/roles en backend. | Moisés (backend) + Matías (UI CRUD) | Requisito de microservicios aclarado y cumplido; BD activa; endpoints responden; CRUD se ejecuta desde app para operaciones requeridas. |
| IE3.1.3 API externa pública consumida con Retrofit, integrada visualmente | 5% | Parcial alto | `repository/ApiClient.kt` define `DummyJsonApi` (`https://dummyjson.com/`) y `McmovilApi`. `repository/ProductoRepository.kt`; `viewmodel/DetalleEquipoViewModel.kt`; UI detalle equipo muestra referencia externa (según código/documentación). | Lectura estática. | No comprobado en vivo. Se debe mantener separación visual/lógica de datos propios vs externos. | Matías | Se ve dato externo en pantalla, con manejo de carga/error, sin reemplazar datos del backend. |
| IE3.2.1 Pruebas unitarias funcionales; cobertura >=80% lógica Android | 10% | No comprobado | Tests Android: 16 archivos, 52 métodos `@Test` (`app/src/test/...`). Tests backend: 4 archivos, 14 `@Test`. JaCoCo Android configurado en `app/build.gradle.kts` (`jacocoTestReport`, incluye repository/viewmodel/ValidacionSolicitud/ApiDtoKt). JaCoCo backend en `backend/mcmovil-api/build.gradle`. | Conteo estático de tests. | No se ejecutaron pruebas ni se generó reporte de cobertura. No se sabe si >=80% lógica Android. | Matías (Android) + Moisés (backend) | Comandos ejecutados con evidencia; tests pasan; reporte JaCoCo muestra >=80% en lógica Android acordada; exclusiones justificadas. |
| IE3.3.1 APK firmado + configuración Gradle + `.jks` | 5% | Parcial | `app/build.gradle.kts` tiene `signingConfigs.release` y `buildTypes.release.signingConfig`. Archivo `MCmovilCare/app/mcmovil-care.jks`. APK: `MCmovilCare/app/release/mcmovil-care-release.apk`. Evidencias: `SHA256SUMS.txt`, `verificacion-firma.txt`, `docs/evidencias/captura-apk-firmado.png`. | Inspección de artefactos/config. | No se verificó instalación/arranque en dispositivo limpio. Clave está en repo (solo académica; confirmar manejo seguro). | Matías | APK release instala y abre; firma verificable; proceso de generación documentado. |

## Requisitos transversales obligatorios (PDF)

| Requisito | Estado | Evidencia | Brecha / acción |
|---|---|---|---|
| Tema definido y contextualizado | Parcial | README/DOCUMENTACION: servicio técnico MCmovil Care. | Mantener y justificar en defensa; alinear nuevas funciones al mismo contexto. |
| >=1 API externa pública | Parcial alto | DummyJSON en `ApiClient.kt` / `ProductoRepository.kt`. | Probar en vivo y mostrar en demo. |
| Backend propio con microservicios funcionales + BD + CRUD local/externo + endpoints | Parcial | Spring Boot + MySQL + endpoints CRUD. | Aclarar “microservicios necesarios”; asegurar CRUD completo y BD activa. |
| >=2 recursos nativos | Parcial alto | Cámara + galería + permisos runtime. | Probar en dispositivo/emulador. |
| Pruebas unitarias lógica frontend | Parcial | 52 tests Android. | Ejecutar y medir cobertura real. |
| APK firmado | Parcial | APK + `.jks` + signing config. | Verificar instalación/arranque. |
| Evidencia autoría (GitHub/Trello/commits) | Parcial | GitHub/Trello en README; historial EV4 de ambos. | Falta evidencia EFT real y Trello actualizado. |
| 4 roles de usuario con privilegios diferenciados | Falta | No hay auth/roles en código. | Implementar modelo de roles + autorización backend + UI por rol. |
| Formularios internos funcionales | Parcial | Solicitud. | Agregar login/registro/recuperación/perfil y CRUD faltante. |
| Personalización visual propia | Parcial | Theme/strings/nombre MCmovil Care. | Revisar logo/colores consistentes en nuevas pantallas. |
| Login, registro, recuperación contraseña, modificación perfil | Falta | No implementado. | Prioridad crítica. |
| Todas las pantallas funcionales y navegación fluida | Parcial | Flujo taller existente. | Completar flujos de cuenta/rol y probar. |
| Almacenamiento local y externo diferenciados y justificados | Parcial | Room local; MySQL remoto/local por API. | Documentar claramente y demostrar. |
| Gestión de estado desacoplada | Parcial alto | MVVM + StateFlow. | Mantener en nuevas features. |
| Animaciones funcionales y transiciones suaves | Parcial | `AnimatedVisibility` en `DetalleAtencionScreen.kt`. | Evaluar agregar transición de navegación/animación adicional útil. |

## Riesgos principales (priorizados)

1. **R1 Crítico:** faltan 4 roles + auth completa + autorización backend.
2. **R2 Crítico:** CRUD desde app no cubre todo lo esperado por pauta/negocio.
3. **R3 Alto:** cobertura 80% Android no demostrada con ejecución real.
4. **R4 Alto:** trazabilidad EFT (ramas/commits/fechas reales/Trello) aún no construida.
5. **R5 Alto:** demo puede fallar por entorno (MySQL, ngrok, permisos, emulador).
6. **R6 Medio:** “microservicios necesarios” puede exigir más de un servicio; requiere decisión/justificación.
7. **R7 Medio:** complejidad de seguridad puede dificultar defensa si no se diseña simple.

## Evidencia de inspección (esta sesión)

- Git clonado: `C:\Users\Matiu\Documents\mcmovil-care`.
- `git status`: limpio en `main` antes de crear rama.
- `git log`: último commit `302cdd5` (2026-11-27), sin commits 2025/2026-12-15/16.
- `ev4-final` y `main` apuntan al mismo commit.
- PDF EFT localizado: `C:\Users\Matiu\Downloads\EFT_DSY1105_Encargo_ Estudiante.pdf`.
- Android tests detectados: 52 (`@Test`). Backend tests detectados: 14.
- No se ejecutaron builds/tests/emuladores/servicios.
