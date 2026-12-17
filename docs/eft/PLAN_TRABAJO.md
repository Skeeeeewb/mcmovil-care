# Plan de trabajo — EFT DSY1105 (MCmovil Care)

## Contexto
- **Proyecto:** MCmovil Care (servicio técnico móvil).
- **Repositorio:** https://github.com/Skeeeeewb/mcmovil-care
- **Base Git aprobada:** `main` = `ev4-final` = `302cdd5` (2026-11-27).
- **Rama de trabajo EFT:** `eft/transversal` (creada localmente el 2026-12-16 desde `main`).
- **Integrantes:** Matías Muñoz (matias.munoz.c05@gmail.com) / Moisés Pontigo (moisespontigo25@gmail.com).
- **Restricción:** no inventar actividad; distinguir fecha prevista, fecha real y commit.

## Estado de planificación (honesto)

| Fecha | Tipo | Estado | Evidencia | Nota |
|---|---|---|---|---|
| 2025-12-15 | Planificación solicitada por pauta/equipo | Sin evidencia Git verificable en repo | No hay commits en esa fecha (`git log`) | Se puede registrar como fecha prevista de planificación, no como ejecución comprobada. |
| 2025-12-16 | Planificación/diagnóstico | En curso (real) | Inspección local + creación rama `eft/transversal` + docs EFT (esta sesión) | Los commits deben crearse solo cuando haya trabajo real comprobado y aprobado. |
| Jornadas posteriores | Planificación | Pendiente | N/A | Se completará con fechas reales. |

## Distribución propuesta (equilibrada)

### Matías Muñoz (Android)
- UI Compose, navegación, formularios, validaciones visibles.
- ViewModels/estado (`StateFlow`), integración Retrofit.
- Recursos nativos/permisos (cámara/galería) y pruebas en emulador/dispositivo.
- Pruebas unitarias Android + cobertura JaCoCo.
- APK firmado/generación/verificación.

### Moisés Pontigo (Backend)
- Spring Boot, modelos/servicios/repositorios/controladores.
- MySQL, scripts/datos, endpoints y CRUD.
- Seguridad/roles/autorización backend.
- Pruebas unitarias backend y cobertura.
- Soporte de despliegue local para demo.

### Compartido
- Integración app-backend-DB.
- Revisión cruzada (el responsable explica y el otro revisa).
- Trello, README/DOCUMENTACION, matriz de pauta, defensa.
- Ensayo de modificación en vivo.

## Backlog priorizado (por impacto en nota)

| Prioridad | ID | Tarea | Responsable | Depende de | Evidencia de aceptación | Estado |
|---:|---|---|---|---|---|---|
| P0 | T-01 | Confirmar PDF EFT y matriz de requisitos | Ambos | PDF disponible | `docs/eft/MATRIZ_PAUTA.md` | Hecho (diagnóstico inicial) |
| P0 | T-02 | Confirmar base Git y crear rama EFT | Ambos | Aprobación | rama `eft/transversal` desde `302cdd5` | Hecho |
| P0 | T-03 | Crear documentación EFT base | Ambos | T-01 | `docs/eft/*` | Hecho (inicial) |
| P1 | T-04 | Definir arquitectura auth/roles (2-3 alternativas) | Ambos | T-01 | decisión aprobada en `DECISIONES.md` | Pendiente aprobación |
| P1 | T-05 | Modelo Usuario/Rol (4 roles) + persistencia MySQL | Moisés | T-04 | entidades/tablas/seed + pruebas | Pendiente |
| P1 | T-06 | Endpoints login/registro/recuperación/modificar perfil | Moisés | T-05 | endpoints funcionales + validaciones | Pendiente |
| P1 | T-07 | Autorización por rol en backend | Moisés | T-05 | reglas por endpoint + pruebas 403/200 | Pendiente |
| P1 | T-08 | Pantallas auth/perfil Android + navegación | Matías | T-04/T-06 | UI funcional + validaciones | Pendiente |
| P1 | T-09 | Sesión/rol en app (almacenamiento local seguro básico) | Matías | T-06 | sesión persiste/cierra; rol visible | Pendiente |
| P1 | T-10 | Integración end-to-end auth/roles | Ambos | T-07/T-08/T-09 | demo con 4 roles | Pendiente |
| P2 | T-11 | CRUD completo desde UI (según entidades requeridas) | Matías + Moisés | T-10 | crear/listar/editar/eliminar en app | Pendiente |
| P2 | T-12 | Validaciones y mensajes/íconos por campo en formularios | Matías | T-11 | validación fuera de UI + feedback visual | Pendiente |
| P2 | T-13 | Revisión “microservicios necesarios” y ajuste mínimo defendible | Ambos | PDF/docente | decisión documentada/implementada | Pendiente |
| P3 | T-14 | Pruebas unitarias Android faltantes (VM/repo/validación) | Matías | features estables | tests pasan | Pendiente |
| P3 | T-15 | Cobertura JaCoCo >=80% lógica Android | Matías | T-14 | reporte HTML/XML con % | Pendiente |
| P3 | T-16 | Pruebas backend auth/roles/CRUD | Moisés | T-07/T-11 | tests pasan | Pendiente |
| P3 | T-17 | Prueba recursos nativos + permisos en dispositivo/emulador | Matías | build funcional | evidencia concedido/denegado | Pendiente |
| P4 | T-18 | Generar y verificar APK firmado + instalar | Matías | build estable | APK instala y abre | Pendiente |
| P4 | T-19 | Actualizar README/DOCUMENTACION y docs EFT finales | Ambos | features completas | docs coherentes y verificables | Pendiente |
| P4 | T-20 | Ensayo defensa (15 min c/u) + ejercicios en vivo | Ambos | T-19 | guion + preguntas + cambios prácticos | Pendiente |

## Plan por bloques (~10 min) — propuesta de ejecución

> Los bloques son unidades de trabajo. Solo se commitea si el bloque queda terminado y comprobado. No se fuerza tiempo ni commits vacíos.

### Jornada real actual (2026-12-16) — diagnóstico
- B01 (Ambos, 10-15m): localizar PDF + clonar repo + revisar Git. **Realizado**.
- B02 (Ambos, 10-15m): inspección código Android/backend y brechas. **Realizado**.
- B03 (Ambos, 10-15m): crear rama `eft/transversal` y docs EFT iniciales. **En curso**.
- B04 (Ambos, 10m): decidir arquitectura auth/roles/recuperación. **Pendiente aprobación**.

### Próxima jornada (fecha real a registrar)
- B05 (Moisés): esquema Usuario/Rol + seed 4 roles.
- B06 (Moisés): login/registro backend.
- B07 (Moisés): recuperación contraseña (flujo simple).
- B08 (Moisés): perfil + autorización por rol.
- B09 (Matías): pantallas login/registro.
- B10 (Matías): recuperación/perfil UI.
- B11 (Matías): sesión local + navegación por rol.
- B12 (Ambos): integración y pruebas end-to-end.

### Jornada siguiente
- B13-B16: CRUD UI + endpoints + validaciones.
- B17-B20: pruebas/cobertura JaCoCo + fixes.
- B21-B22: APK firmado + verificación instalación.
- B23-B24: docs finales + ensayo defensa.

## Plantilla de registro por bloque/commit (obligatoria antes de commitear)

- Fecha prevista:
- Fecha real ejecución:
- Responsable:
- Archivos modificados:
- Resumen:
- Pruebas realizadas:
- Resultado:
- Commit hash:
- Aprobación usuario:

## Commits propuestos (solo cuando corresponda)

No hay commits de implementación propuestos aún. El próximo commit candidato (si lo aprueban) sería únicamente de documentación EFT inicial, con archivos y diff mostrados antes de ejecutar.

## Criterio para marcar “Hecho”

Una tarea solo pasa a “Hecho” si:
1. Existe evidencia en archivo/código.
2. Se ejecutó prueba correspondiente (o se deja explícito “No comprobado”).
3. El responsable puede explicar el cambio.
4. El usuario aprobó el commit.

## Estado final verificado (2026-12-17)

- Rama de trabajo: `eft/transversal` en `20c5fa4fe3346f29071e66072b1cf52161b6957e`.
- Tests Android: 22 suites / 84 tests; cobertura Android en scope configurado: 80.0% instrucciones / 56.9% ramas.
- Tests backend: 5 suites / 22 tests.
- APK release: `MCmovilCare/app/release/mcmovil-care-release.apk`; SHA-256 `b4a4c65c2648055f46805693b4b07a2d03fb9b99055459d3863ad716706be54d`; firma v2 verificada.
- Runtime E2E con MySQL, backend y dispositivo/emulador no fue posible en el entorno de esta sesión; ver `docs/evidencias/C4A_VERIFICACION.md`.
- Documentos actualizados: `docs/eft/MATRIZ_PAUTA.md`, `docs/eft/DEFENSA.md`, `docs/eft/DECISIONES.md`, `docs/evidencias/C4A_VERIFICACION.md`.
