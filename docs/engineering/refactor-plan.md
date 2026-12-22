# Plan de refactorización de GresK

Estado de las 23 fases y de cada módulo frente a [`module-checklist.md`](module-checklist.md).
Las normas están en [`conventions.md`](conventions.md). Se actualiza al cerrar cada fase.

## Fases

| Fase | Nombre | Estado | Fecha | Commits |
|---|---|---|---|---|
| 1 | Higiene de repos, configuración y normas del proyecto | Hecha | 2026-12-21 | Ver «Fase 1» |
| 2 | Integración continua y red de seguridad de tests | Hecha | 2026-12-21 | Ver «Fase 2» |
| 3 | Bugs críticos de la compra y validación de entradas | Hecha | 2026-12-21 | Ver «Fase 3» |
| 4 | Núcleo compartido, errores y plataforma técnica | Hecha | 2026-12-21 | Ver «Fase 4» |
| 5 | Seguridad y autenticación | Hecha | 2026-12-22 | Ver «Fase 5» |
| 6 | Fase 6 (por definir) | Pendiente | — | — |
| 7 | Fase 7 (por definir) | Pendiente | — | — |
| 8 | Fase 8 (por definir) | Pendiente | — | — |
| 9 | Fase 9 (por definir) | Pendiente | — | — |
| 10 | Fase 10 (por definir) | Pendiente | — | — |
| 11 | Fase 11 (por definir) | Pendiente | — | — |
| 12 | Fase 12 (por definir) | Pendiente | — | — |
| 13 | Fase 13 (por definir) | Pendiente | — | — |
| 14 | Fase 14 (por definir) | Pendiente | — | — |
| 15 | Fase 15 (por definir) | Pendiente | — | — |
| 16 | Fase 16 (por definir) | Pendiente | — | — |
| 17 | Fase 17 (por definir) | Pendiente | — | — |
| 18 | Fase 18 (por definir) | Pendiente | — | — |
| 19 | Fase 19 (por definir) | Pendiente | — | — |
| 20 | Fase 20 (por definir) | Pendiente | — | — |
| 21 | Fase 21 (por definir) | Pendiente | — | — |
| 22 | Fase 22 (por definir) | Pendiente | — | — |
| 23 | Fase 23 (por definir) | Pendiente | — | — |

## Fase 1

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `55697c8` | Normas, checklist, este plan y ADR-001, 002, 003 y 006 |
| backend | `49c98c7` | Limpieza del repo, plantilla de PR, smoke test en `scripts/` |
| backend | `3ee1f39` | Migración V89: tipos de columna iguales que las entidades; horas locales sin conversión |
| backend | `6d67691` | Perfiles dev, test y prod, CORS por variable y `.env.example` |
| backend | `fbd9adc` | `docker-compose.yml` y `Dockerfile` |
| frontend | `b8680f1`, `5c618ec`, `e571129`, `557712c`, `ae2fb8f` | npm único, una configuración de Next, Docker standalone, normas y limpieza de IDE |

Pendientes que deja la fase (sin fase asignada todavía):

- **Datos de ejemplo:** `V9__createSeed.sql` los inserta en todos los entornos, producción incluida.
- **CORS:** resuelto en la Fase 5: solo valen los orígenes de `GRESK_CORS_ALLOWED_ORIGINS`.
- **Esquema de desarrollo:** `ddl-auto: update` amplió longitudes de texto y precisiones numéricas en bases de datos
  locales ya existentes. Hibernate no lo comprueba; se iguala recreando la base local.
- **Salud:** `/actuator/health` da 503 si el SMTP no responde. Para comprobaciones externas, usar `/actuator/health/liveness`.
- **Smoke test:** 13 de 90 comprobaciones apuntan a rutas o flujos antiguos (detalle en su cabecera).
- **Frontend:** `npm run lint` (39 errores) y `npm run typecheck` (componentes de `components/ui` sin sus dependencias)
  ya fallaban antes de la fase. `ignoreBuildErrors` se quita en la Fase 19.

## Fase 2

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `0068e17` | Propiedad `gresk.scheduling.enabled` para apagar los jobs en los tests |
| backend | `cec1e3b` | Unitarios (`*Test`) e integración (`*IT`) separados, `AbstractIntegrationTest`, dobles externos y JaCoCo |
| backend | `653c19c` | `ArchitectureTest` con las violaciones congeladas en `archunit_store` |
| backend | `aeafa88` | `EndpointSecurityInventoryTest` |
| backend | `0de2685` | Workflows `CI` y `Seguridad`, Dependabot |
| frontend | `6f8f888`, `fffba6a`, `b8922df` | Node 24, errores de ESLint congelados, workflows y Dependabot |

459 tests: 408 unitarios y 51 de integración, todos en verde. Todas las migraciones Flyway (hasta la V89) se aplican
sobre una base vacía.

### Bug detectado, corregido en la Fase 5

- **El enlace público del EPK pide iniciar sesión** (`artist`): `GET /api/v1/public/epk/{token}` está pensado para abrirse
  desde un email o WhatsApp, pero no está en la lista blanca de `SecurityConfig`. Lo detectó `EndpointSecurityInventoryTest`.

### Violaciones congeladas

| Regla | Violaciones |
|---|--:|
| Un módulo solo usa la `api` de otro | 2631 |
| `application` no depende de `infrastructure` | 154 |
| Los controllers no usan repositorios ni entidades | 54 |
| `domain` no depende de Spring, JPA ni `infrastructure` | 31 |
| `shared` no depende de `modules` | 30 |
| `@ControllerAdvice` solo en `shared.infrastructure.web` | 24 |
| `domain` no depende de `application` | 7 |
| `@Entity` solo en `infrastructure.persistence` | 2 |
| `@RestController` solo en `infrastructure.web` | 1 |
| **Total** | **2934** |

Además, 16 endpoints sin `@PreAuthorize` en la lista `SIN_ROL_DECLARADO` de `EndpointSecurityInventoryTest`: 7 de
`promoter`, 5 de `discovery`, 3 de `user` y el enlace del EPK. Exigen sesión, pero no un rol. La Fase 5 los corrige y la
lista desaparece.

En el frontend, 39 errores de ESLint en `eslint-suppressions.json`.

### Cobertura inicial (JaCoCo, unitarios e integración)

| Módulo | Líneas | Ramas | Líneas de `domain` + `application` |
|---|--:|--:|--:|
| **Total** | 37,1 % | 33,3 % | 41,2 % |
| `account` | 3,2 % | 2,2 % | 3,1 % |
| `agenda` | 3,4 % | 0,4 % | 3,2 % |
| `artist` | 20,7 % | 25,0 % | 19,4 % |
| `booking` | 25,8 % | 26,5 % | 33,0 % |
| `contract` | 83,4 % | 62,6 % | 83,7 % |
| `curation` | 36,7 % | 70,4 % | 62,9 % |
| `discovery` | 33,9 % | 25,6 % | 39,2 % |
| `email` | 70,2 % | 54,9 % | 83,6 % |
| `event` | 28,4 % | 25,3 % | 33,8 % |
| `expense` | 87,2 % | 66,3 % | 86,1 % |
| `finance` | 40,7 % | 28,0 % | 41,3 % |
| `infrastructure` (paquete raíz) y arranque | 48,3 % | 23,1 % | — |
| `journal` | 50,7 % | 48,6 % | 68,6 % |
| `logistics` | 1,1 % | 0,0 % | 0,6 % |
| `musicdna` | 57,9 % | 68,6 % | 91,9 % |
| `overview` | 36,6 % | 51,8 % | 62,9 % |
| `passport` | 1,5 % | 0,0 % | 0,0 % |
| `promoter` | 2,2 % | 1,2 % | 3,0 % |
| `quotation` | 3,2 % | 0,0 % | 3,6 % |
| `review` | 8,0 % | 10,1 % | 7,0 % |
| `rider` | 72,7 % | 55,1 % | 69,9 % |
| `setlist` | 2,9 % | 0,0 % | 2,4 % |
| `shared` | 46,6 % | 31,2 % | 50,0 % |
| `show` | 24,9 % | 14,0 % | 22,7 % |
| `social` | 25,7 % | 43,8 % | 44,3 % |
| `supplier` | 8,3 % | 0,0 % | 12,2 % |
| `tastemaker` | 31,2 % | 47,8 % | 54,7 % |
| `tendencias` | 34,6 % | 51,5 % | 46,4 % |
| `ticket` | 43,0 % | 56,9 % | 57,1 % |
| `user` | 2,7 % | 0,7 % | 4,2 % |
| `venue` | 9,4 % | 5,6 % | 16,1 % |

### Pendientes que deja la fase

- **Umbral de cobertura:** configurado al 80 % y desactivado (`jacoco.check.skip` en el `pom.xml`) hasta el final del plan.
- **`typecheck` del frontend:** se ejecuta en la CI sin bloquear, hasta la Fase 19.
- **Conexiones externas con URL fija en el código** (Gmail, Google Calendar, Outlook, Google Places y RSS): en los tests son
  mocks. Para probarlas con WireMock, la URL tiene que ser configurable.

## Fase 3

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `69f79f0` | Bug 8: el puerto de eventos devuelve su tipo, sin cast |
| backend | `ba6a98e` | `@Version` en `EventEntity` (V90) y `EventRatingApi` para las medias de reseñas |
| backend | `2d3801b` | Bug 2: solo se venden eventos publicados y sin empezar. Errores 404 y 409 con `code` |
| backend | `488ea3a` | Bug 1: las plazas se reservan con un `UPDATE` atómico |
| backend | `1edbd0c` | Bug 4: una sola pasarela simulada; en `prod` no arranca sin `GRESK_PAYMENTS_ALLOW_FAKE=true` |
| backend | `978047b` | Bug 3: compra en tres pasos y job de expiración con ShedLock (V91 y V92). `TicketApi` |
| backend | `23cb06d` | Bug 5: la segunda entrada responde 409 aunque lleguen a la vez |
| backend | `28dd121` | Bug 6: escanear la entrada de otra promotora responde 404 |
| backend | `787c8b7` | Bug 7: los efectos de comprar y escanear van después del commit ([`domain-events.md`](../domain-events.md)) |
| backend | `5e08411` | `TicketPurchaseAndScanIT` |
| frontend | `708c17e` | Estados y códigos de error nuevos, venta cerrada al empezar y aviso de pago simulado |

Bug encontrado y corregido: el QR se generaba con un id distinto al de la entrada, así que ninguna comprada en la app se
podía escanear. La V91 corrige también las que ya existían.

**Almacén de ArchUnit:** la fase quita más violaciones de las que añade («un módulo solo usa la `api` de otro» pasa de 2631 a
2563). Añade 7 líneas nuevas, registradas a propósito: usos de `UserId` y `EventId` en `Ticket`, `TicketReservationService` y
`TicketQueryService`. Desaparecen cuando esos ids pasen a `shared.domain.id`.

Decisiones pendientes:

- **Día del evento:** el escaneo no comprueba la fecha, así que una entrada se puede validar cualquier día.
- **Cobro sin entrada:** si el pago va bien y la confirmación falla, queda un error en el log con el id del cobro, pero no hay
  devolución automática. Con la pasarela simulada no hay dinero; hay que resolverlo antes de conectar una real.
- **Sellos y atribuciones:** si el listener falla no se reintenta.

Pendientes para la Fase 7 (`event`):

- Ampliar el aforo de un evento `SOLD_OUT` no lo devuelve a la venta.

## Fase 4

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `6f1c298` | `traceId` por petición en el log y en `X-Trace-Id` |
| backend | `fb4d2de` | Jerarquía única de errores, `GlobalExceptionHandler` con ProblemDetail y 24 advices de módulo borrados |
| backend | `8a9818d` | Ids que cruzan módulos en `shared.domain.id` |
| backend | `b36f6df` | `PageQuery` y `PageResult` en los puertos de dominio |
| backend | `7b3bbfc` | `PageResponse` (`content`, `page`, `size`, `total`) y máximo de 100 por página |
| backend | `58b8c59` | `FileUpload` en lugar de `MultipartFile` fuera de los controllers |
| backend | `a8352c2` | `AuthToken` en el dominio de `account` |
| backend | `f1d8df0` | `com.gresk.infrastructure` desaparece; la plataforma vive en `shared.infrastructure` |
| backend | `fa0a6df` | Clientes externos con tiempos límite, reintento, circuit breaker y caché ([`external-clients.md`](external-clients.md)) |
| backend | `ffd2bea` | ShedLock en todos los jobs y hora de Madrid en los de hora fija |
| backend | `4620c37` | Ejecutor de `@Async` con límites, `traceId` y registro de errores |
| frontend | `8766bd1` | Lee ProblemDetail y muestra los errores por campo |
| frontend | `3b8a4a9` | Usa la respuesta paginada estándar |

Cambios de código HTTP:

| Caso | Antes | Ahora |
|---|---|---|
| Petición sin sesión o con token no válido | 403 | 401 |
| Dato no válido detectado por el código (`IllegalArgumentException`) | 422 | 400 |
| Contrato, enlaces compartidos, envío por email y ficha de Explora con datos no válidos | 422 | 422 (sin cambio) |
| Parámetro ausente, con formato erróneo o JSON mal formado | 500 o 400 | 400 |
| Página negativa o tamaño 0 | 500 | 400 |
| Nombre, descripción, contraseña, ciudad, puntos, id, contacto, caché o redes no válidos | 500 | 400 |
| `UnauthorizedException` | 500 | 401 |
| Cuenta, género o artículo de catálogo inexistentes | 500 | 404 |
| Artista duplicado, promotora ya activa, cuenta ya suspendida, presupuesto ya confirmado, sustitución ya decidida, Gmail sin conectar | 500 | 409 |
| Restricción de integridad de la base de datos | 500 | 409 |
| Fichero demasiado grande | 413 en algunos módulos | 413 en todos |
| Imagen vacía | 500 | 422 |
| Fallo del proveedor de vídeo | 422 | 502 |
| Fallo del proveedor de imágenes o de la clasificación de emails | 500 | 502 |

El cuerpo de error pasa de `{error}` a ProblemDetail. En las listas paginadas, `totalElements` y `totalPages` pasan a `total`.

**Reglas de arquitectura:** «solo `shared` tiene `@ControllerAdvice`» y «`shared` no depende de módulos» ya no admiten
excepciones, y una regla nueva impide que vuelva `com.gresk.infrastructure`. «Un módulo solo usa la `api` de otro» baja de 2554 a
919. Por eso `AccountJwtTokenGenerator` y `AdminAccountSeeder` están en `account` y no en `shared`.

Ya estaba hecho: `AssetId` vive en `AssetId.java`; no queda ningún `ImageId`.

Pendiente para la fase de cada módulo:

- Unos 300 `IllegalArgumentException` técnicos responden 400 con el código genérico `INVALID_ARGUMENT`. Al migrar cada módulo,
  darles excepción y código propios.
- Listas que aún salen sin `total`: `social`, `tastemaker`, reseñas, crónicas, emails y administración.
- `GetUsersForAdminHandler` y `GetPromotersForAdminHandler` usan `Pageable` en la capa de aplicación.
- `messages_ca.properties` y `messages_en.properties` tienen la estructura, pero falta traducirlos.
- `ContractSignedEventListener` escucha dentro de la transacción de la firma: si la cola de `@Async` se llenara, fallaría la firma.
- Los jobs comparten un solo hilo (valor por defecto de Spring): uno largo, como el mensual de MusicBrainz, retrasa a los demás.
- La canción del radar se resuelve en el `ForkJoinPool` común, fuera del ejecutor de `@Async`: esos logs no llevan `traceId`.

## Fase 5

Qué hay y por qué está en [`security.md`](../security.md); lo necesario para publicarlo, en [`deployment.md`](../deployment.md).

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `cafe0bc` | ContentSniffer pasa de email a shared |
| backend | `9ae7c94` | Límite y tipo real de cada fichero subido |
| backend | `708291a` | Logs sin emails completos ni tokens |
| backend | `bf2483b` | Límites de peticiones con 429 y de tamaño del cuerpo |
| backend | `cff5ee9` | El webhook de Gmail verifica el JWT de Google |
| backend | `df58025` | Los webhooks de calendario responden 401 sin el secreto |
| backend | `2e70a4a` | Un borrador solo lo ve su promotora |
| backend | `be6bdb8` | El contrato público no enseña el email de las partes |
| backend | `55e2b4f` | Contraseñas de 10 caracteres o más y sin las comunes |
| backend | `00dc34d` | Sesiones renovables, cabeceras de seguridad y CORS cerrado |
| frontend | `81522f0` | Token solo en memoria y sesión que se renueva sola |
| frontend | `2bd0f8d` | Contraseña de 10 caracteres y el motivo si no vale |
| frontend | `5a0c515` | El contrato público deja de esperar el email de las partes |
| frontend | `a9e0b20` | Cómo funcionan ahora la sesión y los roles |

Cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Sesión | JWT de 24 h en `localStorage` | Access token de 15 min en memoria y cookie renovable de 30 días |
| Promotora pendiente o cuenta suspendida al entrar | 401, como una contraseña mala | 403 `ACCOUNT_PENDING_APPROVAL` o `ACCOUNT_SUSPENDED` |
| Contraseña al registrarse | Desde 6 u 8 caracteres | Desde 10, sin las comunes |
| Demasiados intentos | Sin límite | 429 con `Retry-After` |
| `GET /events/{id}` de un borrador ajeno | Se veía | 404 |
| Contrato público | Con el email de las partes | Sin él |
| `GET /public/epk/{token}` | Pedía sesión | Público, como estaba previsto |
| Aviso de calendario sin el secreto correcto | 200 y se ignoraba | 401 |
| Avatar, logo, cartel y foto | Hasta 25 MB, sin mirar el contenido | 5 o 10 MB y tipo comprobado |
| Backend caído al entrar | El frontend fingía una sesión | Mensaje de error |

`EndpointSecurityInventoryTest` ya no tiene lista de incumplimientos: solo la de endpoints públicos, igual a la de
`security.md`. **Almacén de ArchUnit:** una violación menos; 17 cambian de firma sin añadir dependencias (`findDraftListing`
recibe ahora quién pregunta).

Pendientes que deja la fase:

- **Antes de producción:** cambiar los secretos que están en el historial público y poner los dominios propios. Sin ellos, la
  sesión se pierde al recargar.
- Recuperar la contraseña, verificar el email y segundo factor para `ADMIN`: no existen.
- Los límites se cuentan en cada instancia; con más de una hará falta un almacén común.
- Los tokens OAuth no guardan con qué clave se cifraron: cambiarla obliga a volver a conectar las cuentas.
- Las rutas simuladas de `app/api/v1` del frontend no comprueban la firma del token. No las usa la aplicación real.

## Módulos

Bloques de la checklist: **A** estructura · **B** arquitectura hexagonal · **C** fronteras · **D** persistencia · **E** API REST ·
**F** errores · **G** seguridad · **H** eventos y jobs · **I** tests · **J** documentación.

☐ pendiente · ◐ en curso · ☑ hecho

| Módulo | A | B | C | D | E | F | G | H | I | J |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `account` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `agenda` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `artist` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `booking` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `contract` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `curation` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `discovery` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `email` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `event` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `expense` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `finance` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `journal` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `logistics` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `musicdna` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `overview` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `passport` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `promoter` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `quotation` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `review` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `rider` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `setlist` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `show` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `social` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `supplier` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `tastemaker` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `tendencias` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `ticket` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `user` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `venue` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |

El plan partía de 28 módulos; con `expense` (gastos y cierre de producción, añadido en diciembre de 2026) son 29.
