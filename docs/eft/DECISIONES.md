# Decisiones — EFT DSY1105 (MCmovil Care)

> Registro de decisiones técnicas. No inventa decisiones pasadas; solo registra decisiones verificadas o propuestas aprobadas.

## Decisiones verificadas (históricas, por evidencia repo)

| ID | Decisión | Evidencia | Estado | Nota |
|---|---|---|---|---|
| D-001 | Usar Android Kotlin + Jetpack Compose + MVVM | Estructura `ui/viewmodel/repository/model`, `README.md`, `DOCUMENTACION.md` | Verificada | Mantener para EFT (baja curva de defensa). |
| D-002 | Usar Spring Boot + MySQL como backend propio | `backend/mcmovil-api/*`, `application.properties` | Verificada | Mantener. |
| D-003 | Usar Retrofit para backend propio y DummyJSON externa | `repository/ApiClient.kt` | Verificada | Cumple API externa; falta demostrar en vivo. |
| D-004 | Persistencia local con Room + fotos en almacenamiento interno | `AppDatabase.kt`, DAOs/Entities, `FotoRepository.kt` | Verificada | Mantener patrón. |
| D-005 | Recursos nativos: cámara y galería con permisos runtime | `AndroidManifest.xml`, `SolicitudScreen.kt`, `DetalleAtencionScreen.kt` | Verificada | Falta prueba runtime. |
| D-006 | Base de entrega EV4 en `main` y tag `ev4-final` (mismo commit) | `git log`, `git tag`, `git merge-base` | Verificada | `302cdd5`. |
| D-007 | Crear rama `eft/transversal` desde `main/ev4-final` | Comando Git ejecutado en sesión 2026-12-16 | Verificada | Rama local creada; no push. |

## Decisiones (aprobadas en esta sesión)

### D-008 — Arquitectura de autenticación y 4 roles (CRÍTICA) — APROBADA

**Problema:** EFT exige 4 roles con privilegios diferenciados, login/registro/recuperación/modificación de perfil y autorización en backend.

#### Alternativa A (recomendada): Auth simple propia en Spring Boot + sesión persistida en Android
- **Backend:** tabla `usuarios` + enum/tabla `roles` (4 roles) + endpoints `/api/auth/*` y `/api/usuarios/perfil`; contraseñas con hash BCrypt (Spring Security Crypto, sin configurar JWT complejo).
- **Sesión:** token opaco aleatorio (UUID) guardado en BD con expiración, enviado por header `Authorization: Bearer <token>`.
- **Android:** login/registro/recuperación/perfil; DataStore guarda token y rol; interceptor Retrofit agrega token.
- **Ventajas:** defendible, estándar suficiente, autorización real en backend, sin depender de servicios externos.
- **Desventajas:** hay que implementar varias pantallas/endpoints y manejo de 401/403.
- **Dificultad implementación:** Media.
- **Dificultad defensa:** Media-baja (se puede explicar fácil: usuario → login → token → backend valida rol).
- **Impacto:** toca backend (seguridad, entidades, controllers), Android (pantallas, DataStore, interceptor), tests.

#### Alternativa B: Spring Security + JWT completo
- **Backend:** Spring Security Filter Chain + JWT access/refresh.
- **Ventajas:** solución “profesional”.
- **Desventajas:** más complejidad (filtros, claims, expiración, refresh), mayor riesgo de errores y difícil de modificar en defensa.
- **Dificultad implementación:** Alta.
- **Dificultad defensa:** Alta.
- **Impacto:** alto en backend y pruebas.

#### Alternativa C: Solo login local en Android (sin auth real backend)
- **Ventajas:** rápida en UI.
- **Desventajas:** **no cumple** autorización real en backend ni seguridad exigida; riesgo alto de nota baja.
- **Dificultad implementación:** Baja.
- **Dificultad defensa:** Mala (fácilmente refutable).
- **Impacto:** insuficiente para pauta.

**Recomendación/estado:** Alternativa A **aprobada e implementada** (auth simple + 4 roles).

### D-009 — Modelo de 4 roles (CRÍTICA) — APROBADA

**Problema:** la pauta exige mínimo 4 roles con privilegios diferenciados.

#### Alternativa A (recomendada): roles de negocio MCmovil Care
- `CLIENTE`: ver sus equipos/solicitudes/atenciones, crear solicitud, aceptar/rechazar cotización, ver perfil.
- `TECNICO`: ver/gestionar atenciones asignadas o generales, actualizar diagnóstico/estado/cotización.
- `ADMIN`: CRUD completo de equipos/usuarios/solicitudes/atenciones, asignar roles.
- `SUPERVISOR`: lectura global + reportes/seguimiento + cambiar estados/decisiones (sin administración total de usuarios).

**Ventajas:** encaja con el dominio real del proyecto; fácil de justificar.  
**Riesgo:** requiere definir reglas exactas por endpoint/pantalla.

#### Alternativa B: roles genéricos
- `ADMIN`, `USER`, `GUEST`, `SUPPORT`.
- **Ventajas:** simple.
- **Desventajas:** menos creíble para el contexto de servicio técnico; privilegios más artificiales.

**Recomendación/estado:** Alternativa A **aprobada e implementada** (roles de negocio MCmovil Care).

### D-010 — Recuperación de contraseña (CRÍTICA)

**Problema:** la pauta exige recuperación de contraseña; no hay correo/SMTP configurado.

#### Alternativa A (recomendada): código de recuperación temporal en BD (modo académico)
- Usuario solicita recuperación con correo; backend genera código temporal (expira 15 min) y lo guarda en BD.
- Endpoint `POST /api/auth/recuperar` genera el código y responde mensaje genérico + `codigoDemo` para pruebas locales/defensa (sin SMTP).
- Endpoint `POST /api/auth/restablecer` valida correo + código + expiración + uso único y actualiza contraseña con BCrypt.
- **Ventajas:** implementable localmente, defendible, no depende de SMTP.
- **Desventajas:** no envía correo real.

#### Alternativa B: envío real de correo SMTP
- **Ventajas:** más real.
- **Desventajas:** requiere credenciales/configuración externa, riesgo de fallar en demo.

#### Alternativa C: “reset” manual por admin
- **Ventajas:** fácil.
- **Desventajas:** probablemente no cumpla “recuperación de contraseña” desde flujo usuario.

**Recomendación/estado:** Alternativa A **aprobada e implementada (B1/B2)**. `codigoDemo` es una simulación académica local porque no hay proveedor de correo configurado.

### D-011 — “Microservicios necesarios” (ALTA) — APROBADA

**Problema:** PDF exige “microservicios necesarios…”; hoy existe 1 backend monolítico (`mcmovil-api`).

#### Alternativa A (recomendada inicial): mantener 1 backend y justificar + confirmar con docente
- Mantener `mcmovil-api` bien modularizado (controllers/services/repos) y preparar justificación.
- **Ventajas:** bajo riesgo técnico.
- **Desventajas:** puede no cumplir interpretación estricta.

#### Alternativa B: separar en 2 microservicios mínimos
- `auth-service` (usuarios/roles/auth) + `operacion-service` (equipos/atenciones/solicitudes/decisiones).
- **Ventajas:** cumple mejor la palabra “microservicios”.
- **Desventajas:** más complejidad de puertos, CORS, URLs, despliegue y defensa.

#### Alternativa C: 3+ microservicios
- **Ventajas:** muy explícito.
- **Desventajas:** sobreingeniería y alto riesgo para demo/defensa.

**Recomendación/estado:** Alternativa A (M1) **aprobada**: mantener 1 backend modular y justificar (decisión aprobada).

### D-012 — Estrategia de CRUD UI (ALTA) — APROBADA

**Problema:** backend tiene CRUD para varias entidades, pero UI no lo expone completo.

#### Alternativa A (recomendada): CRUD por rol en pantallas simples
- Admin: gestionar equipos/usuarios.
- Técnico/Admin: gestionar atenciones.
- Cliente: crear solicitud y ver/editar perfil; eliminar/cancelar solicitud propia si se define.
- **Ventajas:** cumple negocio y privilegios.
- **Desventajas:** más pantallas.

#### Alternativa B: una sola pantalla “admin CRUD” genérica
- **Ventajas:** menos navegación.
- **Desventajas:** UX confusa y peor defensa.

**Recomendación/estado:** Alternativa A **aprobada e implementada** (CRUD por rol).

## Formato para nuevas decisiones

- ID:
- Fecha:
- Problema:
- Alternativas:
- Decisión aprobada:
- Quién aprobó:
- Motivo:
- Impacto:
- Riesgos:
- Evidencia (commit/archivo):
