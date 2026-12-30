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
| 6 | Módulos de identidad y perfiles: `account`, `user` y `promoter` | Hecha | 2026-12-22 | Ver «Fase 6» |
| 7 | Catálogo y asistencia: `venue`, `event`, `ticket`, `review` y `setlist` | Hecha | 2026-12-22 | Ver «Fase 7» |
| 8 | Artistas: `artist` | Hecha | 2026-12-23 | Ver «Fase 8» |
| 9 | Descubrimiento y ADN musical: `discovery` y `musicdna` | Hecha | 2026-12-23 | Ver «Fase 9» |
| 10 | Comunidad del fan: `social`, `curation`, `journal`, `tastemaker` y `passport` | Hecha | 2026-12-23 | Ver «Fase 10» |
| 11 | Producciones, reservas y agenda: `show`, `booking` y `agenda` | Hecha | 2026-12-23 | Ver «Fase 11» |
| 12 | Producción técnica y viajes: `rider` y `logistics` | Hecha | 2026-12-23 | Ver «Fase 12» |
| 13 | CRM: `supplier`, `quotation` y `finance` | Hecha | 2026-12-24 | Ver «Fase 13» |
| 14 | CRM: contratos, `contract` | Hecha | 2026-12-24 | Ver «Fase 14» |
| 15 | CRM: email inteligente, `email` | Hecha | 2026-12-24 | Ver «Fase 15» |
| 16 | Tendencias y resumen: `trends` y `overview` | Hecha | 2026-12-24 | Ver «Fase 16» |
| 17 | Fronteras entre módulos, eventos y jobs (verificación final) | Hecha | 2026-12-24 | Ver «Fase 17» |
| 18 | Consolidación de migraciones Flyway | Hecha | 2026-12-24 | Ver «Fase 18» |
| 19 | Frontend: limpieza y arquitectura | Hecha | 2026-12-24 | Ver «Fase 19» |
| 20 | Frontend: tests, accesibilidad, rendimiento y landing | Hecha | 2026-12-24 | Ver «Fase 20» |
| 21 | Documentación técnica global y por funcionalidad | Hecha | 2026-12-24 | Ver «Fase 21» |
| 22 | Observabilidad, despliegue y entorno de demo | Hecha | 2026-12-24 | Ver «Fase 22» |
| 23 | Revisión final y versión 0.1.0-mvp | Hecha a falta de publicar | 2026-12-25 | Ver «Fase 23» |
| 24 | Pantallas de logística de gira | Hecha | 2026-12-25 | Ver «Fase 24» |

## Decisiones de producto cerradas

Tomadas el 25 de diciembre de 2026 sobre lo que las fases dejaron abierto. Lo programado está en esta rama, con las migraciones V13 a V16; el detalle, en
[`CHANGELOG.md`](../../CHANGELOG.md).

| Tema | Decisión | Estado |
|---|---|---|
| Cancelar una producción | Cancela su concierto y sus entradas, que quedan marcadas para devolver | Hecho |
| Concierto terminado | 8 horas después de empezar | Hecho |
| Hora de entrada | Desde 6 horas antes hasta 8 después | Hecho |
| Cobro que no se confirma | Se devuelve solo | Con el pago real |
| Quién valora | Quien tiene la entrada escaneada, sin plazo | Hecho |
| Nota de un artista | Solo reseñas verificadas | Hecho |
| Venta anticipada | Se comprueba al comprar | Hecho |
| ADN de una cuenta privada | Solo para quien la sigue | Hecho |
| NIF y dirección en el enlace público de un contrato | Se mantienen: quien lo abre es la otra parte | Sin cambios |
| Creador retirado | Lo que publicó deja de verse | Hecho |
| Diario reportado | Decide el administrador; nada se retira solo | Sin cambios |
| Necesidades de los viajeros | Se borran 30 días después de la gira | Hecho |
| Mismo Spotify en dos promotoras | Permitido | Hecho |
| Editar un artista | Con el mismo formulario que el alta | Hecho |
| Proveedor de cada línea de la cotización | Lo elige la promotora; el más barato es una sugerencia | Hecho |
| Fecha nueva que choca con una exclusividad | Avisa y deja guardar | Hecho |
| Viabilidad al crear una producción | Obligatoria para vender: ya no pone «opcional» | Hecho |
| Umbral de votos en una ciudad | El panel avisa durante un mes | Hecho |
| Qué correos lee la IA | Solo las conversaciones con la etiqueta de Gmail que elige la promotora | Hecho |
| Pantallas de la logística de gira | Se hacen antes de presentar | En su propia rama |
| Dónde se enseña la demo | En el portátil de Javier. Para presentar no hace falta publicar nada | Decidido |

**Se queda como está:** Vercel y Render, licencia propietaria, Claude Haiku 4.5, firma de contratos fuera de la aplicación y los ocho módulos que leen por SQL.

**Después de presentar:** Spring Boot 4, pasar la demo de la base antigua a la nueva, y las series y los calendarios externos de la agenda.

**Al publicar:** activar Plausible y que cada despliegue lo apruebe Javier (entorno `production` de GitHub).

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

- **Datos de ejemplo:** resuelto en la Fase 18: solo los carga el perfil `dev`.
- **CORS:** resuelto en la Fase 5: solo valen los orígenes de `GRESK_CORS_ALLOWED_ORIGINS`.
- **Esquema de desarrollo:** `ddl-auto: update` amplió longitudes de texto y precisiones numéricas en bases de datos
  locales ya existentes. Hibernate no lo comprueba; se iguala recreando la base local.
- **Salud:** `/actuator/health` daba 503 si el SMTP no respondía. *Resuelto en la fase 22.*
- **Smoke test:** 13 de 90 comprobaciones apuntan a rutas o flujos antiguos (detalle en su cabecera).
- **Frontend:** `npm run lint` (39 errores) y `npm run typecheck` (componentes de `components/ui` sin sus dependencias)
  ya fallaban antes de la fase. Resuelto en la Fase 19.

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

- **Umbral de cobertura:** resuelto en la Fase 17.
- **`typecheck` del frontend:** resuelto en la Fase 19.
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

- **Día del evento:** el escaneo no comprueba la fecha, así que una entrada se puede validar cualquier día. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Cobro sin entrada:** si el pago va bien y la confirmación falla, queda un error en el log con el id del cobro, pero no hay
  devolución automática. Con la pasarela simulada no hay dinero; hay que resolverlo antes de conectar una real. **→ [decidido](#decisiones-de-producto-cerradas).**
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

## Fase 6

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `351e2f5` | Tests por HTTP del comportamiento que había en los tres módulos |
| backend | `a55ab53` | `AccountApi`, puertos de entrada y paquetes estándar |
| backend | `8905281` | Registro todo o nada: si algo falla, ni cuenta ni imagen |
| backend | `6cf8f22` | Listados de administración paginados |
| backend | `e1c4558` | Tests de `account` |
| backend | `e629305` | README de `account` y eventos de registro |
| backend | `c1534a1` | El cálculo del ADN musical leía una columna que ya no existe |
| backend | `71b6b45` | `UserApi`, `EventCatalogApi` y `ArtistCatalogApi`; recomendador de música fuera del adaptador de Spotify |
| backend | `43af632` | Hora de Madrid en los conciertos recomendados |
| backend | `4855161` | Tests de `user` |
| backend | `104f8f8` | README de `user` |
| backend | `26094cc` | `PromoterApi`, puertos de lectura y `persitence` → `persistence` |
| backend | `8da9af6` | Los asistentes del panel incluyen las entradas escaneadas |
| backend | `eed4419` | Tests de `promoter` |
| backend | `291564c` | V94: índice de demanda por ciudad y cuatro índices repetidos menos |
| backend | `0aaa19d` | README de `promoter` |
| backend | `d0dc288` | Ejemplos en Swagger |
| frontend | `144d257` | Páginas en los listados de promotoras y usuarios del panel de administración |

Cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| `GET /admin/users` y `GET /admin/promoters` | Lista completa | Página (`content`, `page`, `size`, `total`), de 20 en 20 y 100 como máximo |
| Registro | 201 | 201 con `Location` |
| Registro que falla a medias | Podía quedar la imagen en Cloudinary | No queda nada |
| Género que no existe | 400 `INVALID_ARGUMENT` | 400 `INVALID_GENRE` |
| Dirección o país vacíos | 400 `INVALID_ARGUMENT` | 400 `VALIDATION_FAILED` con el campo, o `INVALID_ADDRESS` |
| Estado de cuenta que no existe al filtrar | 400 `INVALID_ARGUMENT` | 400 `INVALID_ACCOUNT_STATUS` |
| Hora de los conciertos recomendados | La del servidor | La de Madrid |
| Asistentes en el panel de la promotora | Sin las entradas ya escaneadas | Con ellas |
| ADN musical | El cálculo fallaba siempre | Se calcula |

**Almacén de ArchUnit:** ninguna violación de los tres módulos. «Un módulo solo usa la `api` de otro» baja de 919 a 800 y
«`application` no depende de `infrastructure`», de 153 a 85. Una línea de `event` cambia de texto porque cambia el tipo de un
parámetro; no es una dependencia nueva.

**Cobertura de `domain` + `application`** (líneas): `account` 98,9 %, `user` 100 %, `promoter` 100 %.

### Checklist

☑ cumplido · números: ver las notas

| Punto | `account` | `user` | `promoter` |
|---|:-:|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | ☑ | No publica | No publica |
| **A** `*UseCase` + `*Service` | ☑ | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ | ☑ | ☑ |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ | ☑ | ☑ |
| **C** Solo usa la `api` de otros módulos | ☑ (1) | ☑ | ☑ (1) |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ | ☑ | ☑ |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ (2) | ☑ (3) |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ | ☑ |
| **E** Listados paginados | ☑ | No tiene | (3) |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` genéricos | ☑ | ☑ | ☑ |
| **G** Rol en cada endpoint y públicos justificados en `security.md` | ☑ | ☑ | ☑ |
| **H** Listeners | ☑ | ☑ (4) | ☑ (4) |
| **H** Jobs con zona horaria y ShedLock | ☑ | No tiene | No tiene |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ | ☑ |
| **J** README, Javadoc y `domain-events.md` | ☑ | ☑ | ☑ |

1. Sus modelos de lectura unen con SQL tablas de otros módulos: los listados de administración en `account` y las cifras del
   panel en `promoter`. No importan código ajeno. El motivo está en cada README.
2. La búsqueda de perfiles recorre la tabla (`LIKE '%texto%'`). Con decenas de miles de fans hará falta un índice de trigramas.
3. `GET /promoters/me/events` devuelve todos los conciertos de la promotora: producciones y finanzas suman sobre la lista
   entera. Paginarla exige mover antes esos totales al backend.
4. Síncronos y en la transacción del registro, a propósito: [`domain-events.md`](../domain-events.md).

`docs/modules.md` todavía no existe.

### Pendientes que deja la fase

- **`event` y `artist`:** `EventCatalogApi` y `ArtistCatalogApi` son mínimas y las implementan adaptadores de persistencia. Al
  migrar cada módulo, pasarlas a un servicio de aplicación.
- **`review`:** `AttendedEventsController` (`GET /users/me/events`) viene de `user` sin cambios; le falta la migración completa.
- **Imágenes sustituidas:** al cambiar de avatar o de logo, la anterior se queda en Cloudinary.
- **Ciudad en texto libre:** «Barcelona» y «BCN» son dos ciudades en perfiles, filtros y recomendaciones.

## Fase 7

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `5cdd4e9` | Paquetes, `VenueApi` y puertos de `venue`; V95 |
| backend | `371c628` | Tests de `venue` |
| backend | `16567d4` | README de `venue` |
| backend | `2ce73aa` | `FlashDeal`, `api` de `event` para el resto de módulos y casos de uso separados |
| backend | `87f9978` | Tests de `event` |
| backend | `bada999` | README de `event` |
| backend | `6e7153b` | Estructura de `setlist`, permiso al confirmar y votos simultáneos; V98 |
| backend | `d3e31d0` | `TicketApi`, `ReviewApi` y `SocialApi`; estructura de los dos módulos; V96 y V97 |
| backend | `e840b25` | Tests de `ticket` |
| backend | `acd41d7` | Tests de `review` |
| backend | `b68f073` | Tests de `setlist` |
| backend | `826b001` | Las consultas SQL de los dos módulos que tocó la fase, contra PostgreSQL |
| backend | `9f68780` | README de los tres módulos y `domain-events.md` |
| backend | `b5f6368` | Los conciertos anteriores al catálogo conservan su sala |
| frontend | `3faf3c0` | El catálogo de salas se pide por páginas |
| frontend | `b6ad72a` | La última hora se pide por páginas |
| frontend | `68c685c` | Las entradas y las reseñas se piden por páginas |

`ticket` y `review` van en un solo commit de refactor: `review` usa las entradas, y a medias no compilaba. Ese commit, el de
`event` y el de `setlist` llevan también los cambios de comportamiento de la tabla.

Cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| `GET /venues`, ofertas de última hora, `GET /users/me/tickets`, `GET /users/me/events`, `GET /reviews/users/me`, `/reviews/events/{id}` y `/reviews/following` | Lista completa | Página, 20 por defecto y 100 como máximo |
| Evento, QR, entrada o reseña de otra persona | 403 | 404 |
| Comprar, reseñar y proponer una canción | 201 | 201 con `Location` |
| Dos reseñas a la vez del mismo concierto | 409 `DATA_CONFLICT` | 409 `REVIEW_ALREADY_EXISTS` |
| «Me gusta», votos y propuestas de canciones simultáneos | Se podían perder | Cuentan todos |
| Confirmar el setlist de un concierto | Cualquier promotora | Solo la del concierto |
| Proponer una canción para un evento que no existe | 409 | 404 |
| Ampliar el aforo de un evento agotado | Seguía agotado | Vuelve a la venta |
| Publicar un evento que ya estuvo a la venta | Se podía, y sumaba otro concierto a sus artistas | 422 |
| Conciertos anteriores al catálogo de salas | Sin sala, y al editarlos se borraba su nombre | Con su nombre y `venueId` a `null` |

**Almacén de ArchUnit:** ninguna violación de los cinco módulos. «Un módulo solo usa la `api` de otro» baja de 800 a 411 y
«`application` no depende de `infrastructure`», de 85 a 62. Las líneas nuevas son dependencias de `artist` con `contract` que ya
existían y cambian de texto porque cambia la firma del método.

**Cobertura de `domain` + `application`** (líneas): `venue` 100 %, `event` 100 %, `ticket` 96,8 %, `review` 99,5 %, `setlist` 100 %.
El total del backend queda en el 52,6 %.

### Checklist

☑ cumplido · números: ver las notas

| Punto | `venue` | `event` | `ticket` | `review` | `setlist` |
|---|:-:|:-:|:-:|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ | ☑ | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | No publica | No publica | ☑ | ☑ | ☑ |
| **A** `*UseCase` + `*Service` | ☑ | ☑ | ☑ | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ | ☑ | ☑ | ☑ | ☑ |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ | ☑ | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ | ☑ | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ | ☑ | ☑ | ☑ | ☑ |
| **C** Solo usa la `api` de otros módulos | ☑ | ☑ | ☑ | ☑ | ☑ |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ | ☑ | ☑ | ☑ | ☑ |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ | ☑ | ☑ | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ | ☑ | ☑ | ☑ |
| **E** Listados paginados | ☑ | ☑ | ☑ | ☑ | No tiene |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ | ☑ | ☑ (1) | ☑ | ☑ |
| **G** Rol en cada endpoint, recursos ajenos 404 y públicos en `security.md` | ☑ (2) | ☑ | ☑ | ☑ | ☑ |
| **H** Listeners y jobs | No tiene | ☑ (1) | ☑ (1) | No tiene | No tiene |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ | ☑ | ☑ | ☑ |
| **J** README, Javadoc y `domain-events.md` | ☑ | ☑ | ☑ | ☑ | ☑ |

1. Quedan `catch (RuntimeException)` en la compra, que libera la plaza y relanza el error, y en los jobs, para que un evento o
   una entrada que falla no pare a los demás.
2. Editar una sala sin permiso sigue dando 403 `VENUE_NOT_EDITABLE`: el catálogo es público y la sala no es un recurso oculto.

`docs/modules.md` todavía no existe.

### Reglas de valoración implementadas

Una reseña por persona y evento, con una entrada pagada de ese evento. **No** se exige que la entrada esté escaneada ni que el
concierto haya pasado, y no hay ventana de 48 h. Cada regla tiene su test.

### Pendientes que deja la fase

Decisiones de producto:

- **Quién puede valorar:** el documento de producto pide entrada usada y 48 h de plazo; el código no hace ninguna de las dos. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Media del artista:** cuenta todas las reseñas, pero solo se recalcula cuando llega una verificada. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Eventos terminados y cancelados:** nada pasa un evento a `FINISHED` ni a `CANCELLED`, así que el historial de giras de un
  artista sale vacío. Al cancelar un show, su evento sigue a la venta. **→ [decidido](#decisiones-de-producto-cerradas).**
- **De la Fase 3, aplazadas:** cuándo vale una entrada y qué pasa si se cobra y no se confirma. **→ [decidido](#decisiones-de-producto-cerradas).**

Técnicos:

- **`show`:** al guardar la ficha desde un show, la portada se sube dentro de la transacción.
- **`tendencias`:** resuelto en la Fase 16: las salas más visitadas cuentan también las entradas usadas.
- **`event`:** `revealAt` se guarda pero no oculta nada; el calendario agrupa por días UTC, no de Madrid.
- **`review`:** se puede ocultar una reseña en el dominio, pero no hay caso de uso de moderación.
- **`social`:** `SocialApi` es mínima, solo a quién sigue una persona.

## Fase 8

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `1e74a45` | Recorrido por HTTP del comportamiento que había, antes de tocar nada |
| backend | `28ab0e6` | Subpaquetes `profile`, `epk`, `roster`, `documents`, `metrics` y `explore`, y nombres estándar |
| backend | `c935c3f` | `ArtistApi`, `ArtistTeamApi` y `ArtistCatalogApi`; los demás módulos las usan |
| backend | `9d5bf3d` | `UploadStoragePort`: borra lo subido si no se puede guardar |
| backend | `f14754b` | Propiedad de los datos, jobs repetibles, paginación y bloqueo optimista; V99 y V100 |
| backend | `3c2df01` | Tests de dominio, casos de uso, web y clientes externos |
| backend | `acdcded` | README |
| frontend | `35a91c3` | El panel de artistas, adaptado a la API nueva |

El commit `fix(artist)` reúne persistencia, web, seguridad y jobs: tocan los mismos ficheros y a medias no compilaban.

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Músicos (con pasaporte o DNI), equipo, EPK, tracción e historial de un artista de otra promotora | Se podían leer con su id, y añadirles músicos, equipo o material | 404 |
| Aviso o enlace del EPK de otra promotora | 403 | 404 |
| Añadir un músico desde el panel sin indicar su papel | Error | Se añade; `roleInBand` es opcional |
| Aviso de caducidad ya leído | Se volvía a crear al día siguiente | Uno por documento y fecha de caducidad |
| Texto del aviso | Llevaba el número del documento | Solo el tipo, el músico y los días. V100 limpia los antiguos |
| Repetir la recogida de métricas el mismo día | Fallaba por duplicado | Se salta lo ya medido |
| Descargas simultáneas de un enlace con máximo | Podían superarlo | Nunca lo superan |
| Vincular un perfil de Spotify ya vinculado | 409 `DATA_CONFLICT` | 409 `SPOTIFY_PROFILE_ALREADY_LINKED` |
| `GET /artists/me` y avisos de documentos | Lista completa | Página, 20 por defecto y 100 como máximo |
| Crear una versión o un enlace del EPK | 200 | 201 con `Location` |
| Ciudad o etiquetas de Explora demasiado largas | 422 | 400 `VALIDATION_FAILED` |
| Documento de un músico | Campo `type` | Campo `documentType` |
| Campos que nadie usaba | `imageUrl` en el alta; `createdAt` y `updatedAt` en músicos y equipo | Eliminados |

**Almacén de ArchUnit:** ninguna violación de `artist`. «Un módulo solo usa la `api` de otro» baja de 411 a 254, y «`domain` no
depende de `application`» se queda sin ninguna. Las tres líneas que nombran `ArtistApi` son constructores de `rider` y `contract`
que incumplen la regla por otros parámetros.

**Cobertura de `domain` + `application`** (líneas): `artist` 99,1 % (partía del 19,4 %). El total del backend queda en el 57,8 %.

### Checklist

| Punto | `artist` |
|---|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ |
| **A** Eventos publicados en `api/event` | No publica |
| **A** `*UseCase` + `*Service` | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ |
| **C** Solo usa la `api` de otros módulos | ☑ (1) |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ (2) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ |
| **E** Listados paginados | ☑ (3) |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ (4) |
| **G** Rol en cada endpoint, recursos ajenos 404 y públicos en `security.md` | ☑ |
| **H** Jobs con zona, ShedLock e idempotentes | ☑ |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ |
| **J** README y Javadoc | ☑ |

1. En código. El resumen de la cartera lee por SQL tablas de `event`, `booking` y `contract`, solo lectura: por `api` serían varias
   consultas por artista.
2. Las mediciones de Spotify y Bandsintown no llevan `@Version`: no se modifican nunca.
3. Músicos, equipo, materiales e historial de un artista van enteros: son pocas filas por artista.
4. Quedan `catch (RuntimeException)` en los jobs, para que un artista que falla no pare a los demás, y en los clientes externos.

### Pendientes que deja la fase

Decisiones de producto:

- **Perfil de Spotify único en todo Gresk:** si dos promotoras llevan al mismo grupo, la segunda no puede vincularlo.
- **La ficha de un artista no se puede editar** después del alta, solo su estado y su perfil de Explora.
- **Historial de giras:** sigue vacío mientras nada pase los eventos a `FINISHED` (ver «Fase 7»).

Técnicos:

- **Cloudinary:** al borrar un artista, su foto y su material se quedan allí.
- **Contacto repetido:** se comprueba en el código, sin índice único en la base de datos.
- **Audiencia por ciudad:** siempre vacía; Bandsintown no la da.

## Fase 9

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `2bdf2ef`, `d9fddf2` | Recorrido por HTTP del comportamiento que había, antes de tocar nada |
| backend | `c2d49c1`, `3f134d1` | `discovery`: estructura, puertos, `api` de los demás módulos y persistencia; V101 |
| backend | `38b705d` | Votos de Bring Them: tope diario, votos simultáneos y umbrales |
| backend | `9d33147`, `740114b`, `415df46`, `e204340`, `3c44132` | Descubrimientos, radar, errores, GresK Score y mapa de demanda |
| backend | `5848397` | Tests de `discovery` |
| backend | `c0028cd`, `bf381c5` | Turno por persona en `shared` y evento de `journal` en su `api` |
| backend | `9e59f15` | `musicdna`: estructura, puertos, persistencia, web y tests; V102 |
| backend | `a9f4d62`, `65c8c32`, `20ed789` | Cálculos simultáneos, imagen de la carta y contador de compartidos; V103 |
| backend | `4e88e85` | README de los dos módulos |
| frontend | `c5fa5aa` | La app, adaptada a la API nueva |

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Dirección de la imagen de una carta compartida | Llevaba el id de la persona, y la carta nueva pisaba la imagen de las anteriores | Nombre al azar y una imagen por carta |
| Apuntar que se comparte una carta | Texto libre y sin tope por carta | Cuatro canales, y cuenta una vez por carta, canal y día |
| Dos reseñas seguidas de alguien sin ADN | Podía fallar o duplicar el histórico | Se calcula una vez |
| Retirar un voto de Bring Them | Dejaba votar a otro, sin límite real al día | El tope cuenta los votos dados |
| Repetir un voto activo con el tope agotado | 429 | 200, sin cambios |
| Varias personas llegan a la vez al umbral de una ciudad | El aviso se perdía o el voto fallaba | Un aviso y ningún fallo |
| Votar a un artista que no existe | Error de datos | 404 `ARTIST_NOT_FOUND` |
| Votar sin ciudad en el perfil | Error genérico | 422 `CITY_REQUIRED_TO_VOTE` |
| Radar | Perdía conciertos al este y al oeste, dentro del radio | Salen todos, hasta 100 |
| GresK Score | Contaba como verificado a quien no lo estaba, y las reseñas ocultas | Solo entradas validadas y reseñas publicadas |
| Total del mapa de demanda | Solo las ciudades devueltas | Todas |
| Filtro que no existe o fuera de rango | `INVALID_ARGUMENT`, o se ignoraba | `INVALID_PARAMETER` o `VALIDATION_FAILED`, con el nombre |
| `GET /users/me/discoveries` | Lista completa | Página, 20 por defecto y 100 como máximo |
| `bandcampUrl` en la ficha de Explora | Siempre `null` | Eliminado |

El límite por IP de `POST /music-dna/cards/*/shares` ya estaba (30 por minuto) y lo prueba `HttpHardeningIT`.

**Almacén de ArchUnit:** ninguna violación de `discovery` ni de `musicdna`. «Un módulo solo usa la `api` de otro» baja de 254 a 252.

**Cobertura de `domain` + `application`** (líneas): `discovery` 98,0 % (partía del 39,2 %) y `musicdna` 100,0 % (del 91,9 %). El total
del backend queda en el 61,1 %.

### Checklist

| Punto | `discovery` | `musicdna` |
|---|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | ☑ | No publica |
| **A** `*UseCase` + `*Service` | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ | ☑ |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ (1) | No la necesita nadie |
| **C** Solo usa la `api` de otros módulos | ☑ (2) | ☑ (2) |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ (3) | ☑ (3) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ |
| **E** Listados paginados | ☑ (4) | ☑ (4) |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ (5) | ☑ (5) |
| **G** Rol en cada endpoint, recursos ajenos 404 y públicos en `security.md` | ☑ | ☑ |
| **H** Jobs con zona, ShedLock e idempotentes | ☑ | ☑ |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ |
| **J** README y Javadoc | ☑ | ☑ |

1. Solo eventos: ningún módulo consulta nada de `discovery` en código. `passport` y `promoter` leen sus tablas por SQL.
2. En código. Las búsquedas y los recuentos leen por SQL tablas de otros módulos, solo lectura: por `api` serían miles de consultas.
3. Lo que no se modifica nunca no lleva `@Version`: ciudades y umbrales en `discovery`; histórico, cartas y compartidos en `musicdna`.
4. El radar y el mapa de demanda devuelven 100 resultados como mucho, y el histórico del ADN, 52.
5. Quedan `catch (RuntimeException)` en los jobs, para que un fallo no pare a los demás, y en Spotify y MusicBrainz, que son opcionales.

### Pendientes que deja la fase

Decisiones de producto:

- **ADN de una cuenta privada:** hoy lo ve cualquiera con sesión. Falta decidir si debe ocultarse. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Avisar a las promotoras** cuando una ciudad llega a un umbral: el evento se publica, pero no lo escucha nadie. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Filtro «Oyentes» del radar:** la app lo enseña y el backend no lo aplica.

Técnicos:

- **Cartas antiguas:** su imagen conserva el id de la persona en la dirección hasta que genere otra.
- **`user_artist_discovery` sin claves foráneas:** al borrar un artista o una cuenta quedan filas sin dueño.
- **`top_demand_city` y `top_demand_city_votes`:** resuelto en la Fase 18: ya no existen.

## Fase 10

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `6b52aad` | Recorrido por HTTP del comportamiento que había en los cinco módulos, antes de tocar nada |
| backend | `4acc084`, `156b838`, `fcd399b` | `social`: estructura, `api` con la regla de visibilidad, listas paginadas y tests; V104 |
| backend | `3dc3b75`, `6520cc9`, `1f62a76` | `journal`: estructura, subidas fuera de la transacción, visibilidad, moderación y tests; V105 |
| backend | `d9bdff4` | `curation`: reordenar y quitar elementos ya no falla; V106 |
| backend | `b400516`, `9bf7fcb`, `290df46` | `curation`: estructura, privacidad y tests; V107 |
| backend | `ff7ad46`, `2685c61`, `bf3d3d7` | `tastemaker`: estructura, atribución idempotente, borradores privados y tests; V108 |
| backend | `2b76d1f`, `c33cbe8`, `a11d6c2`, `d78cbcf` | `passport`: estructura, sellos y canjes simultáneos, y tests; V109 |
| backend | `fdf69eb`, `8434c79`, `06e849d`, `b944c35`, `4c1f9a1` | README de los cinco módulos |
| frontend | `1bf8194`, `baa2548`, `dfdc735`, `ed86a0a`, `fd0e721`, `acfe8f8` | La app, adaptada a la API nueva |

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Reordenar una lista o quitar un elemento del medio | 409 | Funciona |
| Editar una entrada del diario en la app | Borraba el enlace al artista y al concierto | Se conservan |
| Diario y listas públicos de una cuenta privada | Los veía cualquiera | Solo quien la sigue |
| Borrador de una recomendación, por su id | Lo leía cualquiera con sesión | 404 salvo para su autor |
| Publicar un borrador con el perfil de creador retirado | Se publicaba | 403 `TASTEMAKER_FORBIDDEN` |
| Misma compra recibida dos veces a la vez | Podía fallar al atribuirla | Se atribuye una vez, sin error |
| Canjes simultáneos del acceso anticipado | Podían pasar del cupo | Van de uno en uno |
| Repetir a la vez el canje de una persona | Error genérico | 409 `EARLY_ACCESS_ALREADY_REDEEMED` |
| Dos sellos a la vez de una persona | El nivel podía contar uno menos | Cuenta todos |
| Guardar el acceso anticipado en el panel | Se guardaba, pero la app enseñaba un error | Se guarda y lo dice |
| Insignias y carteles del pasaporte en la app | No se pintaban bien: la app esperaba otros campos | Ganadas y por ganar, y cartel en `posterUrl` |
| Recurso ajeno o que no se puede ver | 403 en `journal`, `curation`, `tastemaker` y `passport` | 404 |
| Listas de `social`, reportes del diario y listados de `tastemaker` | Lista completa o sin total | Página, 20 por defecto y 100 como máximo |
| `POST` de un adjunto del diario; `DELETE` de un adjunto; seguir una lista | 200 | 201 con `Location`; 204; 204 |

**Almacén de ArchUnit:** ninguna violación de los cinco módulos.

**Cobertura de `domain` + `application`** (líneas): 100 % en los cinco módulos. El total del backend queda en el 65,1 %.

### Checklist

| Punto | `social` | `journal` | `curation` | `tastemaker` | `passport` |
|---|:-:|:-:|:-:|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ | ☑ | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | ☑ | ☑ | No publica | No publica | ☑ |
| **A** `*UseCase` + `*Service` | ☑ | ☑ | ☑ | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ | ☑ | ☑ | ☑ | ☑ |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ | ☑ | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ | ☑ | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ | ☑ (1) | No la necesita nadie | No la necesita nadie | ☑ (1) |
| **C** Solo usa la `api` de otros módulos | ☑ | ☑ | ☑ | ☑ | ☑ (2) |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ (3) | ☑ (3) | ☑ (3) | ☑ (3) | ☑ (3) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ | ☑ | ☑ | ☑ (4) |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ | ☑ | ☑ | ☑ |
| **E** Listados paginados | ☑ | ☑ | ☑ | ☑ | ☑ (4) |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ | ☑ | ☑ | ☑ | ☑ |
| **G** Rol en cada endpoint, recursos ajenos 404 y públicos en `security.md` | ☑ (5) | ☑ | ☑ | ☑ | ☑ |
| **H** Listeners estándar e idempotentes | No tiene | No tiene | No tiene | ☑ | ☑ |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ | ☑ | ☑ | ☑ |
| **J** README y Javadoc | ☑ | ☑ | ☑ | ☑ | ☑ |

1. `discovery` y `musicdna` leen por SQL, solo lectura, `journal_entries` y `passport_stamps`.
2. En código. La insignia `EARLY_DISCOVERER` lee por SQL los descubrimientos de Explora y el cartel del concierto.
3. Lo que se escribe una vez y no cambia no lleva `@Version`: seguimientos, reportes, atribuciones, insignias y canjes.
4. Los sellos de una persona se devuelven todos juntos: son los conciertos a los que ha ido.
5. Una cuenta privada responde 403: que existe es público, porque sale en el buscador.

### Pendientes que deja la fase

Decisiones de producto:

- **ADN de una cuenta privada** (viene de la Fase 9): sigue visible para cualquiera con sesión, mientras que su diario y sus listas ya no. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Reseñas de una cuenta privada:** se ven en la ficha del concierto. Falta decidir si deben ocultarse.
- **Acceso anticipado:** canjearlo solo lo apunta; la compra de entradas no lo comprueba. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Creador retirado:** lo que ya publicó sigue saliendo a sus seguidores. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Moderación del diario:** ni se retira sola una entrada muy reportada ni se avisa a su autor. **→ [decidido](#decisiones-de-producto-cerradas).**

Técnicos:

- **La configuración del acceso anticipado no se puede leer** por API: el panel se abre con los valores por defecto.
- **Seguidores de creadores y de listas:** se devuelven solo con su id, a cualquiera con sesión.
- **Descubrir listas** consulta antes todos los autores con alguna pública; con decenas de miles habrá que guardarlo junto a la lista.
- **`ExternalClientsTest` falla a veces con la máquina muy cargada** (tiempo límite de 400 ms); a solas pasa siempre.

## Fase 11

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `5d786ace`, `93075f97` | Recorrido por HTTP del comportamiento que había en `show` y `booking`, antes de tocar nada |
| backend | `f9dfc234` | `agenda`: cambiar «esta y las siguientes» ya no hace desaparecer la serie, y tests de las entradas |
| backend | `4d68e051` | `finance`: `CostCategory` pasa a `CostType` para no repetir el nombre de `show` |
| backend | `d63d3ff5` | `show`: estructura, `ShowApi`, bloqueo optimista, tests y README; V110 |
| backend | `4043b540` | `booking`: estructura, `BookingApi`, bloqueo optimista, tests y README; V111 |
| backend | `cfdb1a8e` | `agenda`: estructura, `AgendaApi`, calendarios de Google y Outlook, tests y README; V112 |
| frontend | `631895c` | La app, adaptada a la API nueva |

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Sincronizar un calendario por segunda vez | Fallaba siempre | Funciona, y dos a la vez no duplican: la segunda recibe 409 `CALENDAR_SYNC_IN_PROGRESS` |
| Calendario que falla una vez | Se quedaba parado sin decirlo | Queda en `ERROR` con su motivo y se reintenta a los 15 minutos |
| Promotora que retira el permiso en Google o Microsoft | Error genérico | 422 `CALENDAR_AUTHORIZATION_LOST` y la app pide volver a conectar |
| Volver a conectar un calendario | Creaba otra cuenta | Es la misma |
| Evento externo sin título o sin fecha | Rompía la sincronización entera | Entra como «(Sin título)»; sin fecha se salta |
| Google o Microsoft no contestan | La petición esperaba sin límite, con una transacción abierta | 10 segundos, un reintento y circuit breaker, fuera de la transacción |
| Token de Google al retirar el permiso | Iba en la dirección | Va en el cuerpo, y los errores no llevan lo que contestó el proveedor |
| Vuelta de conectar un calendario | La promotora veía un JSON | Vuelve a la página de integraciones, también si falla |
| Cambiar un día y los siguientes de una serie | La serie desaparecía | Se parte en dos |
| Cambiar dos veces el mismo día de una serie | 500 al abrir la agenda | Vale el último cambio |
| Entrada que se repite, al cambiar la hora oficial o el día 31 | Se movía una hora; se quedaba en el 28 | Conserva la hora de Madrid y el día |
| Recordatorio que no se puede enviar | Se daba por enviado | Se reintenta hasta una hora después del comienzo |
| Editar el título de una entrada | Repetía el recordatorio | Solo se repite si cambia la hora |
| Recurso ajeno | 403 | 404 |
| `GET /shows`, `/shows/{id}/timeline` y `/bookings` | Lista completa | Página, 20 por defecto y 100 como máximo |
| `POST` de la bitácora, de una reserva y de la agenda; `DELETE` de un calendario | 200 | 201 con `Location`; 204 |
| Hoja de ruta que no existe | 200 vacío | 404 `DAY_SHEET_NOT_FOUND` |
| Reservas en la app: crear, subir de opción, cambiar de fecha, hitos, gantt y aviso de exclusividad | No funcionaban: la app enviaba y esperaba otros campos | Funcionan |
| Poner un show en opción desde la app | 400 | 72 horas |
| Hora de una entrada creada en la app | Se guardaba con una o dos horas de más | La que se escribe |

**Almacén de ArchUnit:** ninguna violación de los tres módulos.

**Cobertura de `domain` + `application`** (líneas): 100 % en los tres módulos. El total del backend queda en el 75,7 %.

### Checklist

| Punto | `show` | `booking` | `agenda` |
|---|:-:|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | No publica | No publica | No publica |
| **A** `*UseCase` + `*Service` | ☑ | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ | ☑ | ☑ (1) |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ (2) | ☑ (2) | ☑ (2) |
| **C** Solo usa la `api` de otros módulos | ☑ | ☑ | ☑ |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ | ☑ | ☑ (3) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ | ☑ |
| **E** Listados paginados | ☑ | ☑ (4) | ☑ (4) |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ | ☑ | ☑ (5) |
| **G** Rol en cada endpoint, recursos ajenos 404 y públicos en `security.md` | ☑ | ☑ | ☑ |
| **H** Jobs con ShedLock e idempotentes | ☑ | ☑ | ☑ |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ | ☑ |
| **J** README y Javadoc | ☑ | ☑ | ☑ |

1. El cifrado de tokens estaba copiado en `email` y `agenda`: ahora es `TokenCipher`, en `shared`, y cada uno conserva su clave.
2. `overview`, `expense` y `artist` leen por SQL, solo lectura, las tablas de estos módulos.
3. `calendar_event_mappings` no lleva `@Version`: solo la cambia la sincronización de su cuenta, que va de una en una.
4. El gantt, la gira y la vista de la agenda se dibujan enteros; los acota el rango (4 años y 400 días).
5. De los 20 `catch` genéricos quedan los de los bucles de recordatorios, sincronización y canales, y el de desconectar: que falle uno no
   puede parar a los demás. Apuntan el id y el motivo, sin tokens.

### Pendientes que deja la fase

Decisiones de producto:

- **Cancelar una producción deja su concierto a la venta.** Falta decidir si se cancela también y qué pasa con las entradas vendidas. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Cambiar la fecha de una reserva** no vuelve a comprobar la exclusividad. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Series:** el correo de recordatorio solo sale la primera vez, y completar una tarea que se repite las completa todas.
- **Calendarios:** las series no se llevan fuera, ni lo que se cambia o se borra aquí después de haberlo llevado.

Técnicos:

- **Cambiar el nombre o la fecha de un show** no actualiza su concierto: lo hace la app con una segunda llamada.
- **La bitácora admite entradas `STATUS_CHANGE` escritas a mano.**
- **`linkedEventId` y `linkedContractId`** de una reserva existen, pero nada los rellena.
- **Las conexiones de calendario a medias están en memoria:** con varias instancias habrá que guardarlas.
- **Sin probar con cuentas reales de Google ni de Microsoft:** los tests usan servidores simulados.

## Fase 12

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `ab866a38`, `f1c39624` | Recorrido por HTTP del comportamiento que había en `rider` y `logistics`, antes de tocar nada |
| backend | `ada0ca2c`, `2189a83f` | APIs mínimas que necesitaba `rider`: Gmail de la promotora (`email`), su logo (`contract`) y conciertos entre dos fechas (`event`) |
| backend | `38dde8e0` | `rider`: estructura, `RiderApi`, enlaces compartidos en `shared`, PDF separado de su lógica; V113 |
| backend | `5e486da4`, `45af9d29` | `rider`: tests, README y seguridad del enlace público |
| backend | `38bc97de` | `logistics`: los 105 ficheros de `logistics/logistics` pasan a la carpeta de su paquete |
| backend | `47d00c8f`, `52e24cbf` | `logistics`: estructura, seguridad, PDF y tests; V114 |
| frontend | `86876a3` | Riders adaptados a las listas paginadas y al enlace público reducido |

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Recurso ajeno, en los dos módulos | 403 | 404 |
| Enlace público de un rider | Enseñaba el id de la promotora, el token y quién ponía cada cosa | Solo lo que pide el rider y la alternativa aprobada |
| Orden de los ítems, del checklist, del equipo, de los contactos y del grupo de viaje | Cambiaba solo al editar | El que se escribió |
| Quitar un ítem que no existe | 204 | 404 |
| Vincular dos veces a la vez un rider a un concierto | Error genérico | 409 `CHECKLIST_ALREADY_EXISTS` |
| Rider: `version` en el JSON | Valía siempre 1 | No se envía; en la base de datos es el bloqueo optimista |
| Enviar un rider por correo | Dentro de la transacción | Fuera; si el correo falla, el enlace creado sigue activo |
| Fecha del PDF del rider y día de los trayectos | En UTC | En hora de Madrid |
| Cotizar con riders de otra promotora | Se podía | Solo con los propios |
| Crear una gira, un grupo, un itinerario o un hotel sobre algo de otra promotora | Se podía | 404 |
| Guardar un miembro, un trayecto o una habitación con el id de otra gira | Se le quitaba a la otra, aunque fuera de otra promotora | 409 |
| Libro de gira con músicos o equipo ajenos | Enseñaba la caducidad de sus documentos | No salen |
| PDF del libro de gira | Lo escrito por la promotora entraba como HTML: podía cargar imágenes o ficheros del servidor | Es texto |
| Segundo grupo o itinerario de una gira | Error genérico | 409 `TRAVEL_PARTY_ALREADY_EXISTS` o `ITINERARY_ALREADY_EXISTS` |
| Repartir habitaciones de un tipo sin contratar | Se podía | 422 |
| Cambiar el hotel o las noches | Borraba el reparto | Solo se vacía si cambian las habitaciones |
| Reparto automático | Podía juntar a quien había pedido no dormir con el otro | Se respeta en los dos sentidos |
| CSV para el hotel | Ids en lugar de nombres, sin escapar | Nombres, escapados |
| Dato que falta en una lista (contactos, trayectos, habitaciones) | Error genérico | 400 con el campo |
| `GET /riders`, `/artists/{id}/riders`, `/promoter/rider-alerts`, `/logistics/tours`, `/logistics/crew-members` y `/logistics/rooming-lists/by-tour/{id}` | Lista completa | Página, 20 por defecto y 100 como máximo |
| `POST` que crean algo | Sin `Location` | 201 con `Location` |

**Almacén de ArchUnit:** ninguna violación de los dos módulos. `RiderApi` aparece en las de `quotation`, que son suyas y van en su fase.

**Cobertura de `domain` + `application`** (líneas): 100 % en los dos módulos. El total del backend queda en el 83,3 %.

### Checklist

| Punto | `rider` | `logistics` |
|---|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | No publica | No publica |
| **A** `*UseCase` + `*Service` | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ (1) | ☑ |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ | Nadie lo usa |
| **C** Solo usa la `api` de otros módulos | ☑ | ☑ |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ (2) | ☑ (2) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ |
| **E** Listados paginados | ☑ | ☑ |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ (3) | ☑ |
| **G** Rol en cada endpoint, recursos ajenos 404 y públicos en `security.md` | ☑ | ☑ |
| **H** Jobs con ShedLock e idempotentes | ☑ | No tiene |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ |
| **J** README y Javadoc | ☑ | ☑ |

1. El enlace compartido estaba copiado en `rider` y `contract`: ahora es `shared.domain.share`. `UpdateRiderRequest` de `email` pasa a
   `SaveRiderVersionRequest`.
2. La `version` está en los agregados. Sus filas hijas solo cambian a través de ellos.
3. Queda el `catch` del bucle de avisos: que falle uno no puede parar a los demás.

Las tablas `hospitality_*` que quedaron como respaldo se eliminaron en la Fase 18.

### Pendientes que deja la fase

Decisiones de producto:

- **`logistics` no tenía pantallas** en la app. Las tiene desde la Fase 24.
- **Las necesidades de quien viaja pueden ser datos de salud** y no se borran al terminar la gira. Falta decidir cuánto se guardan.

Técnicos:

- **El reparto automático de habitaciones va por orden:** puede decir que no hay sitio cuando otra combinación cabría.
- **Quitar a alguien del grupo** no lo quita de los trayectos ni de las habitaciones.
- **El correo de un contrato** se enviaba dentro de su transacción: resuelto en la Fase 14.

## Fase 13

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `6088d589`, `2c1297f5`, `ea1efac7` | Recorrido por HTTP del comportamiento que había en los tres módulos, antes de tocar nada |
| backend | `f97379a2` | `Money` redondea siempre a céntimos y exige una moneda ISO |
| backend | `2ddafa2f`, `4315aade`, `bd1751ba` | `supplier`: estructura, `SupplierApi`, tests y README; V115 |
| backend | `2e6ba050`, `1aa9d083`, `a6872eba` | `quotation`: estructura, tests y README; V116 |
| backend | `2214f880` | `contract` ofrece en su `api` los datos fiscales de la promotora y un contrato propio |
| backend | `9a07cfdc`, `901cdc14`, `9a4ca175`, `51f01e45`, `6974cb23` | `finance`: estructura, `ArtistPaymentApi`, numeración e inmutabilidad de facturas, tests y README; V117. `expense` pasa a usar solo su `api` |
| frontend | `750fc1c`, `b02ea03`, `e4e539b` | Proveedores, cotización, facturas, liquidaciones y pagos adaptados al contrato nuevo |

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Recurso ajeno, en los tres módulos | 403, o se podía usar | 404 |
| Listados de los tres módulos | Lista completa, sin orden fijo | Página, 20 por defecto y 100 como máximo |
| Números de factura | Con dos a la vez podían chocar, y usaban el año actual en vez del de la factura | Correlativos y sin huecos por promotora, serie y año |
| Anular una factura | Cambiaba de estado y ya | Se emite una rectificativa: `POST /invoices/{id}/rectify` sustituye a `/cancel` |
| Factura emitida | Nada impedía cambiarla | Inmutable en el dominio y en la base de datos |
| Fecha de la factura | Cualquiera | Ni futura ni anterior a la última de su serie |
| PDF de la factura | Sin datos de quien la emite ni el IVA por tipos | Con todo lo que pide el art. 6 del RD 1619/2012. Pasa a ser `GET` |
| Facturar sin datos fiscales de la empresa | Se podía | 422 `INVOICE_ISSUER_INCOMPLETE`, y la app lleva a completarlos |
| Desviación de una factura de proveedor | Comparaba el importe con IVA y el presupuesto sin él: casi todas avisaban | Sin IVA en los dos lados |
| Cambiar un coste con facturas de proveedor | Error genérico, porque borraba y volvía a crear todos | Funciona; quitarlo da 409 `COST_LINE_IN_USE` |
| Presupuesto de un concierto | No se podía volver a leer, y la app no dejaba editarlo | `GET /finance/events/{id}/plan` |
| Dos últimos pagos de una liquidación a la vez | Podía quedarse sin marcar como pagada | Queda pagada |
| Dos cálculos a la vez del mismo acuerdo | Dos borradores | Uno |
| Saldo de una liquidación | No salía en el calendario de pagos del contrato | Sale |
| Comisión de venta mayor que la taquilla | Error | La taquilla neta queda en cero |
| Monedas distintas en un mismo concierto o cotización | Se sumaban | 422 |
| Pagos y facturas de madrugada | Con la fecha de UTC | Con la de Madrid |
| Liquidación nueva en la app | Usaba el id del acuerdo como si fuera el de la liquidación | Cada uno el suyo |
| Confirmar dos veces una cotización | Se podía | 409 |
| Resultado del concierto en la app | No cambiaba al añadir o quitar un coste | Se actualiza |
| Total gastado con un proveedor | Sumaba monedas distintas | Un importe por moneda |

**Almacén de ArchUnit:** ninguna violación de los tres módulos. En tres de `expense`, que siguen siendo suyas, cambia la firma del constructor.

**Cobertura de `domain` + `application`** (líneas): 100 % en los tres módulos. El total del backend queda en el 90,2 %.

### Checklist

| Punto | `supplier` | `quotation` | `finance` |
|---|:-:|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | No publica | No publica | No publica |
| **A** `*UseCase` + `*Service` | ☑ | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ | ☑ | ☑ (1) |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ | Nadie lo usa | ☑ (2) |
| **C** Solo usa la `api` de otros módulos | ☑ | ☑ (3) | ☑ |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ | ☑ | ☑ (4) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ | ☑ |
| **E** Listados paginados | ☑ | ☑ | ☑ |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ | ☑ | ☑ |
| **G** Rol en cada endpoint y recursos ajenos 404 | ☑ | ☑ | ☑ |
| **H** Jobs y eventos | No tiene | No tiene | No tiene |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ | ☑ |
| **J** README y Javadoc | ☑ | ☑ | ☑ |

1. `CostCategory` y `EventNotFoundException` ya no se repiten con `show` y `event`.
2. `expense` lee tablas de `finance` por SQL en su registro y su resumen. Queda para la fase de `expense`.
3. El uso de proveedores lee por SQL el título y la fecha de `events`, para ordenar y paginar en la base de datos.
4. Las fechas de facturas y vencimientos son `LocalDate`: son días, no instantes.

### Decisiones de la fase

- Dos series por promotora y año, `INV` y `RECT`. El contador se bloquea en la misma transacción que guarda la factura.
- Las facturas anteriores no se tocan: siguen sin datos del emisor, y las anuladas sin rectificativa. La numeración continúa desde ellas.
- El IVA se redondea en cada línea, y la rectificación es siempre total.
- Rectificar una factura ya cobrada deja la rectificativa pendiente: es dinero que hay que devolver.

### Pendientes que deja la fase

Decisiones de producto:

- **Las facturas antiguas las tiene que revisar la gestoría**, por si hay que emitir rectificativas de las que se anularon.
- **VeriFactu no está implementado.** La gestoría tiene que confirmar la fecha en que obliga y cómo cumplirlo.
- **Los tipos de retención por defecto son orientativos.** También conviene que los valide la gestoría.
- **La cotización coge el precio más barato de la categoría**, aunque no sea lo que pide el rider, y multiplica por la cantidad incluso los precios cerrados.

Técnicos:

- **No hay rectificación parcial** ni forma de editar un proveedor o retirar un precio.
- **`email`** sigue usándose desde `expense` por una clase interna. Resuelto en la Fase 15; lo de `contract`, en la 14.

## Fase 14

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `9453249c` | Recorrido por HTTP del comportamiento que había, antes de tocar nada |
| backend | `2f3e4ba7` | `email` ofrece la revisión de ficheros en su `api`; la respuesta del enlace compartido pasa a `shared` |
| backend | `7f676266` | `contract`: estructura, puertos, controllers por recurso, `ContractSignedEvent` y V118. `expense` usa su `api` |
| backend | `37de7566`, `7a93b135` | Tests, README, evento y smoke test |
| frontend | `35fd8ed` | Listados por páginas, PDF firmado y comparación de versiones |

En `7f676266` van juntos el refactor y los cambios de comportamiento: el módulo se ha reescrito entero y no había un punto intermedio que compilara.

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Recurso ajeno | 403 | 404 |
| Contratos, contrapartes, versiones, registro, cláusulas y plantillas | Lista completa | Página, 20 por defecto y 100 como máximo |
| Filtros de contratos por estado y tipo | Solo uno a la vez | Se combinan |
| Número de contrato | Con dos a la vez se podía repetir, y el año dependía del servidor | Seguidos por promotora y año de Madrid |
| Correo, S3 y antivirus | Dentro de la transacción | Fuera; si falla el guardado, el PDF subido se borra |
| Tarea de agenda al firmar | Dentro de la firma, siempre en euros y con «null» si faltaba un dato | Después del commit, con su moneda y solo los datos que hay |
| Registro | Se podía cambiar por SQL; no anotaba las copias, las altas con plantilla ni los enlaces | Solo inserción también en la base de datos, y lo anota todo |
| Respuesta del registro | Con IP y huella del documento | Sin ellas |
| PDF firmado en la respuesta | `signedPdfAssetId`, la ruta interna del fichero | `hasSignedPdf` |
| Dos cambios a la vez | Ganaba el último | 409 |
| Moneda que no existe | 500 | 400 |
| Pago sin porcentaje | El PDF fallaba | Sale con un hueco |
| Datos guardados que no se podían leer | Se ignoraban y el contrato salía vacío | Error |
| Copiar un contrato | Perdía la producción | La conserva |
| Contrato creado con plantilla | Sin la marca de la promotora | Con ella |
| Versión guardada | Sin jurisdicción, ciudad ni fecha | Con ellas, desde la V118 |
| Comparar una versión en la app | Inventaba cambios de caché y pagos | Solo los reales, y mira también la retención y la firma |
| Cláusula desactivada | Seguía saliendo en el catálogo propio | No sale |
| Código de cláusula | Lo mandaba el cliente y era único entre todas las promotoras | Lo pone el servidor |
| Logo con dimensiones enormes | Se descomprimía entero en memoria | Se rechaza antes |
| `GET /contracts/stats` y `GET /contracts/{id}/versions/{versionId}` | Nadie los usaba | Fuera |

**Almacén de ArchUnit:** ninguna violación de `contract`; salen 72 líneas. Una de `expense`, que sigue siendo suya, cambia por la firma del constructor.

**Cobertura de `domain` + `application`** (líneas): 100 %. El total del backend queda en el 91,5 %.

### Checklist

| Punto | `contract` |
|---|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ |
| **A** Eventos publicados en `api/event` | ☑ |
| **A** `*UseCase` + `*Service` | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ (1) |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ (2) |
| **B** Sin violaciones en `archunit_store` | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ |
| **C** Solo usa la `api` de otros módulos | ☑ |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ (3) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ |
| **E** Listados paginados | ☑ |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ (4) |
| **G** Rol en cada endpoint y recursos ajenos 404 | ☑ |
| **G** Endpoint público en `docs/security.md` | ☑ |
| **H** Eventos y jobs | ☑ Sin jobs |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ |
| **J** README, Javadoc y `docs/domain-events.md` | ☑ |

1. `DELIVERED` y `VOIDED` se conservan sin uso: los pondrá el proveedor de firma. Sus reglas se prueban.
2. `ContractHistory` y `ContractTemplateFactory` se registran en `infrastructure/config`. `ContractLinkGuard` pasa a `application`, porque
   pregunta a otros módulos.
3. Los logos y las líneas del registro no tienen `@Version`: no cambian nunca.
4. `SignedPdfService` captura cualquier fallo al guardar para borrar de S3 el fichero que ya había subido.

### Decisiones de la fase

- No hay sobre de firma que probar: el código de `signature_envelopes` ya no existía. Se prueban las transiciones del contrato, estado por
  estado, y que uno firmado no se edita.
- El registro se protege con un trigger. Sus filas solo se borran si se borra el contrato entero, que la aplicación no hace.
- Las ediciones de un borrador no se anotan: se guarda solo cada pocos segundos.

### Pendientes que deja la fase

Decisiones de producto:

- **La firma electrónica no está implementada.** Hoy la promotora marca el contrato como firmado o sube el PDF; hay que elegir proveedor.

Técnicos:

- **Tablas sin código:** resuelto en la Fase 18: `signature_envelopes`, `active_signature_envelope_id` y `contract_templates` ya no existen.
- **Las versiones anteriores a la V118** no tienen jurisdicción, ciudad ni fecha, y no se pueden recuperar.
- **El smoke test** se ha puesto al día en contratos, pero no se ha vuelto a ejecutar entero.

## Fase 15

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `3c3dda44` | Recorrido por HTTP del comportamiento que había, antes de tocar nada |
| backend | `76329f44` | `email`: paquetes estándar y servicios de dominio fuera de Spring |
| backend | `59b6a4c5` | `email`: puertos, persistencia, web, Gmail, IA y V119. `expense` usa su `api` |
| backend | `13420b23` | Tests |
| frontend | `13f8497` | Listados por páginas, estado real de Gmail y confirmación del rider |

En `59b6a4c5` van juntos el refactor y los cambios de comportamiento, igual que en la Fase 14 y por el mismo motivo.

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Una lectura de Gmail que falla | Se avanzaba igual y esos correos se perdían | Se vuelve a leer desde el mismo punto |
| El mismo aviso dos veces | Dos lecturas a la vez podían duplicar o fallar | Una sola; la segunda no hace nada |
| Avisos de Gmail | Caducaban a los 7 días y no se renovaban | Se renuevan solos |
| Dos promotoras con el mismo correo | Solo lo recibía la primera | Cada una el suyo |
| Correo a medias al reiniciar | Se quedaba así para siempre | Se retoma a los 10 minutos |
| Aprobar un borrador dos veces a la vez | Se podía enviar dos veces | Una; la otra recibe un error |
| Rider sacado por la IA | Pasaba a ser el del evento sin que nadie lo viera | Es una propuesta hasta que la promotora la confirma |
| Borradores de contratos, cambios, liquidaciones y facturas | Solo lo evitaba el prompt | Lo impide el código |
| Texto del correo en el prompt | Suelto, con la dirección completa de quien escribe | Entre marcas de no fiable y sin la dirección |
| Coste de la IA | Sin límite y con hasta 10 reintentos | Límite diario por promotora y 1 reintento |
| La IA no responde | El correo salía sin clasificar | Sale con lo que digan las reglas y se vuelve a intentar |
| `lastError` | El mensaje de la excepción, con detalles del proveedor | Un código |
| Gmail, IA, S3 y antivirus | Dentro de la transacción | Fuera |
| `GET /email/gmail/status` | No existía, y la web lo llamaba | Estado y último fallo |
| Volver de Google con un error | Un JSON en el navegador | Redirige a los ajustes, que lo explican |
| Recurso ajeno | 403 | 404 |
| Bandeja, conversación, borradores, ficheros y negociaciones de una producción, y versiones de rider | Lista completa | Página, 20 por defecto y 100 como máximo |
| Dos cambios a la vez | Ganaba el último | 409 |
| Ajustes de Gmail en la web | Una dirección inventada, y los fallos no se veían | La cuenta real y el motivo |

**`catch` genéricos:** de 40 quedan 11, los que hacen falta para no perder el estado: apuntan el fallo y siguen, o deshacen y vuelven a lanzar.

**Almacén de ArchUnit:** ninguna violación de `email`; salen las 3 líneas de `expense` que usaban una clase interna.

**Cobertura de `domain` + `application`** (líneas): 98,6 %. El total del backend queda en el 94,8 %.

### Checklist

| Punto | `email` |
|---|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ |
| **A** Eventos publicados en `api/event` | ☑ |
| **A** `*UseCase` + `*Service` | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ (1) |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ (2) |
| **C** Solo usa la `api` de otros módulos | ☑ |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ |
| **E** Listados paginados | ☑ (3) |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ |
| **G** Rol en cada endpoint y recursos ajenos 404 | ☑ |
| **G** Endpoints públicos en `docs/security.md` | ☑ |
| **H** Eventos y jobs | ☑ (4) |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ |
| **J** README, Javadoc y `docs/domain-events.md` | ☑ |

1. `UpdateRiderRequest` y `ShowNotOwnedException` ya se habían resuelto en fases anteriores, y `ContentSniffer` está en `shared`.
2. Nadie importa sus clases internas, pero `expense` y `overview` leen sus tablas con SQL. Va en sus fases.
3. Los ficheros de un correo salen sin paginar: son los de un solo mensaje.
4. Los jobs van por intervalos y no necesitan zona horaria.

### Decisiones de la fase

- **La aprobación humana se garantiza en el código**, no en las instrucciones de la IA: no tiene herramientas y lo que propone no vale hasta que
  alguien lo confirma.
- **300.000 tokens al día por promotora**, unos 100 correos. Se cambia con `AI_DAILY_TOKENS_PER_PROMOTER`.
- **Los riders que ya había** se dan por confirmados, porque hasta ahora valían.
- **Si el envío falla o no contesta**, el borrador vuelve a revisión. No se reenvía solo.

### Pendientes que deja la fase

Decisiones de producto:

- **Qué correos lee la IA.** Hoy, la bandeja entera, también lo personal. Se puede limitar a una etiqueta de Gmail o a contactos conocidos. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Política de privacidad:** Anthropic tiene que constar como encargado del tratamiento.
- **Modelo de Claude:** se mantiene Haiku 4.5. Cambiarlo exige revisar las respuestas y quitar `temperature`, que los modelos nuevos no aceptan.

Técnicos:

- **Los permisos de Google a medias** están en memoria: con varias instancias hay que llevarlos a la base de datos.
- **Las llamadas a Gmail y Claude** se prueban simuladas. Falta una prueba con una cuenta real.

## Fase 16

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `a11b4dd6` | Recorrido por HTTP del comportamiento que había, antes de tocar nada |
| backend | `4d9d5861` | `tendencias` pasa a ser `trends`: estructura, puertos, feeds, web y V120 |
| backend | `96f68433` | `trends`: las clasificaciones cuentan lo que deben |
| backend | `9cd2152b` | `overview`: modelo de lectura sobre las `api` |
| frontend | `d3db3bf` | Crónicas y medios por páginas |

En `4d9d5861` van juntos el refactor y los arreglos de la lectura de feeds: se reescribió entera, y separarlos obligaba a escribirla dos veces.
Las correcciones de las clasificaciones sí van aparte.

Bugs corregidos y cambios que se notan desde fuera:

| Caso | Antes | Ahora |
|---|---|---|
| Conciertos agotados | No contaban en ninguna clasificación, ni en la de los que más se llenan | Cuentan |
| Reseñas ocultas por moderación | Seguían contando | No cuentan |
| Salas más visitadas | Perdían las entradas ya usadas | Cuentan todas las vendidas |
| Lo que cae justo en el cambio de periodo | Contaba en los dos | Cuenta en uno |
| Empates | El orden cambiaba de una petición a otra | Siempre el mismo |
| Caché de las clasificaciones | No acertaba nunca, porque la fecha llevaba milisegundos, y crecía sin límite | Tramos de 5 minutos y 500 entradas por clasificación |
| Periodo que acaba antes de empezar | Lista vacía | 400 `INVALID_PERIOD` |
| Un artículo repetido entre dos medios | Se perdía la lectura entera | Se salta ese y se guardan los demás |
| Más de 10 medios, o varios caídos | Los demás dejaban de leerse | Cada uno va por su cuenta |
| Un medio que no contesta o manda demasiado | Sin límite de tiempo ni de tamaño, y dentro de la transacción | 15 s, 5 MB y fuera |
| Enlaces `javascript:` y títulos con HTML | Se publicaban | No se publican; el HTML se quita |
| Crónica con fecha futura | Se quedaba la primera hasta ese día | Lleva la fecha en que se leyó |
| Un feed que apunta a una dirección interna | Se abría | No, tampoco al redirigir |
| Medio rechazado mientras se leía | Se publicaba y volvía a aprobado | No se publica nada |
| `GET /tendencias/chronicles` y `/admin/feed-sources` | Lista | Página |
| Dos cambios a la vez | Ganaba el último | 409 |

`overview` no cambia nada hacia fuera: el recorrido por HTTP que se escribió antes pasa igual después.

**Almacén de ArchUnit:** salen las 19 líneas de `tendencias`. `overview` no tenía.

**Cobertura de `domain` + `application`** (líneas): `trends` 100,0 %, `overview` 97,2 %. El total del backend queda en el 96,4 %.

### Checklist

| Punto | `trends` | `overview` |
|---|:-:|:-:|
| **A** Paquetes estándar y ruta igual a `package` | ☑ | ☑ |
| **A** Eventos publicados en `api/event` | ☑ (1) | ☑ (1) |
| **A** `*UseCase` + `*Service` | ☑ | ☑ |
| **A** Sin código muerto ni clases duplicadas con otros módulos | ☑ | ☑ |
| **B** `domain` y `application` sin infraestructura; controllers solo con puertos de entrada | ☑ | ☑ |
| **B** Sin violaciones en `archunit_store` | ☑ | ☑ |
| **C** Paquete `api`, y los demás módulos solo usan eso | ☑ (1) | ☑ (1) |
| **C** Solo usa la `api` de otros módulos | ☑ (2) | ☑ |
| **D** `@Version`, sin `@Data`, `@Setter` ni `EAGER`, `Instant` | ☑ | ☑ (3) |
| **D** Sin N+1, con índices y sin listas sin límite | ☑ | ☑ |
| **E** Validación, códigos HTTP y Swagger con ejemplos | ☑ | ☑ |
| **E** Listados paginados | ☑ (4) | ☑ (4) |
| **F** Errores con código estable; sin `@ControllerAdvice` ni `catch` injustificados | ☑ | ☑ |
| **G** Rol en cada endpoint y recursos ajenos 404 | ☑ | ☑ |
| **G** Endpoints públicos en `docs/security.md` | ☑ | ☑ |
| **H** Eventos y jobs | ☑ (5) | ☑ |
| **I** Dominio, casos de uso, controllers e `*IT`; cobertura ≥ 80 % | ☑ | ☑ |
| **J** README y Javadoc | ☑ | ☑ |

1. No publican eventos y nadie necesita nada de ellos, así que no tienen `api`.
2. Las clasificaciones leen tablas ajenas con SQL propio, solo lectura y en una sola clase: son recuentos sobre todos los datos.
3. No tiene tablas.
4. Las clasificaciones son los primeros 100 como mucho. En `overview`, el buscador da 5 de cada y «Sin asignar» los 100 últimos, con el total real.
5. El job va por intervalos y no necesita zona horaria. Es repetible: compara con lo guardado antes de guardar.

### Decisiones de la fase

- **`overview` es un modelo de lectura que pregunta a la `api` de los demás.** No tiene tablas ni puertos de salida. Cada módulo ofrece sus datos en
  una línea (`ShowDirectoryApi`, `ContractDirectoryApi`, `EmailDirectoryApi`, `InstallmentApi`) y comprueba de quién son.
- **Las rutas siguen en `/tendencias`**; solo cambia el nombre del paquete.
- **Sin reintentos ni circuit breaker para los feeds:** cada medio es un servidor distinto y el job vuelve a los 30 minutos.
- **V120 oculta las crónicas cuyo enlace no es una web**, en lugar de borrarlas.

### Pendientes que deja la fase

Decisión de producto:

- **La nota de un telonero.** Una reseña es de toda la noche y cuenta para todo el cartel. Se puede contar solo para el cabeza de cartel.

Técnicos:

- **Feeds:** un dominio que cambie de dirección entre la comprobación y la conexión se salta el filtro. Solo los registra un admin.
- **Buscador:** recorre los datos de la promotora sin índice de texto. Basta para el volumen actual.
- **`expense`** sigue leyendo con SQL las tablas de otros módulos. Va en su fase.

## Fase 17

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `a2fdbb41` | La última violación de ArchUnit |
| backend | `eea55356` | Fuera los ciclos entre módulos |
| backend | `61f977f8` | `expense` según la norma, sin leer tablas de otros, y V121 |
| backend | `cf4ae2f7` | Una tarea pedida dos veces a la agenda no se duplica |
| backend | `0fb391fd` | Spring Modulith, `package-info.java` de cada módulo y `docs/modules` |
| backend | `718d9290` | Registro de eventos con reintentos (V122), `domain-events.md` y `scheduled-jobs.md` |
| backend | `e8aad1e9` | Reglas de ArchUnit estrictas, sin almacén |
| backend | `420f38a1` | Cobertura mínima activada |

El frontend no cambia: ninguna ruta, campo ni código de estado es distinto.

### Cómo queda

- **Módulos:** 29, sin ciclos. El grafo está en [`docs/modules/graph.md`](../modules/graph.md).
- **ArchUnit y Modulith:** en verde, sin excepciones ni violaciones congeladas.
- **Eventos:** 16. 14 siguen el estilo estándar y los dos del registro van en la misma transacción, como estaba documentado.
- **Jobs:** 22, contando el nuevo `event-retry-incomplete`. Todos con ShedLock, y los de hora fija con la de Madrid.
- **Seguridad:** `EndpointSecurityInventoryTest` ya no tenía excepciones congeladas. Solo queda la lista de endpoints públicos, justificada en `security.md`.
- **Cobertura:** 97,2 % de líneas en total. El paquete más bajo de `domain` y `application` está en el 87,8 %. `expense`, en el 99,8 %.

### Ciclos que había

| Ciclo | Cómo se ha roto |
|---|---|
| `artist` con `event`, `ticket` y `contract`, por el historial de conciertos | El historial pasa a `overview`, con la misma ruta |
| `artist` con `email`, por los avisos de documentos | Los emails de la cuenta de GresK los envía `shared` |
| `rider` con `contract`, por el logo del PDF | `rider` declara `PromoterLogoProvider` y `contract` lo implementa |
| `finance` con `expense`, por los gastos reales | `finance` declara `ProductionCostProvider` y `expense` lo implementa |

### Cambios que se notan

| Caso | Antes | Ahora |
|---|---|---|
| Falla el sello, la atribución, el ADN o la tarea de la agenda | Se perdía | Se reintenta cada hora durante dos días |
| Dos cambios a la vez en un gasto | Ganaba el último | 409 |
| Fecha de un pago apuntado de madrugada | La del servidor | La de Madrid |
| Crear un gasto | 201 | 201 con `Location` |

### Checklist de `expense`

No estaba en ninguna fase. Cumple los diez bloques, con dos diferencias a propósito que explica su README: valida en el dominio para no cambiar los códigos de
error, y redondea con `HALF_UP` para no mover céntimos de gastos ya apuntados.

### Pendientes que deja la fase

- **SQL que lee tablas de otros módulos:** quedan 8 módulos (`artist`, `discovery`, `musicdna`, `passport`, `promoter`, `quotation`, `review` y `trends`). Solo leen, y son
  consultas que cruzan muchas filas. Ni ArchUnit ni Modulith las ven: las vigila `CrossModuleSqlTest` y están en [`docs/modules`](../modules/README.md).
- **Eventos sin quien los escuche:** 7 (`social`, `passport`, `setlist` y `discovery`). Se quedan para las notificaciones.
- **Al desplegar un cambio en un evento**, comprobar antes que `event_publication` está vacía.
- **Entregas abandonadas:** el job avisa en el log a los dos días. No hay una alerta que llegue a nadie.

## Fase 18

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `a0ffbd02` | 123 migraciones pasan a 12; `DatabaseSchemaIT` y datos de prueba propios |
| backend | `7e5e1fa0` | Datos de ejemplo solo en el perfil `dev` |
| backend | `docs: guía de la base de datos` | `database.md`, `trasladar-base.sh` y documentación al día |

El frontend no cambia. Los números de migración que citan las fases anteriores son los antiguos: están en el historial de git, hasta `306c212f`.

### Diferencias de esquema a propósito

Se comparó el catálogo de PostgreSQL antes y después: tablas, columnas, tipos, valores por defecto, restricciones, índices y disparadores.

| Qué | Detalle |
|---|---|
| Tablas eliminadas | `hospitality_riders`, `hospitality_rider_line_items`, `signature_envelopes` y `contract_templates` |
| Columnas eliminadas | `contracts.active_signature_envelope_id`; `artist_discovery_profile.top_demand_city` y `top_demand_city_votes`; `contract_audit_trail.ip_address`, `user_agent` y `document_hash`; `email_entities.entity_value_normalized` |
| Nombres | 315 restricciones e índices siguen ahora la norma. Ninguna tabla ni columna cambia de nombre |
| Índices | 10 nuevos en claves foráneas y 9 repetidos menos |
| `CHECK` | 129 nuevos: valores de los enums, importes y cantidades no negativos, porcentajes y notas |
| `contract_versions.status` | Ya no admite `DRAFT_REVISION`, que no existe en el código |
| Descripciones | Todas las tablas tienen `COMMENT` |

Se quitaron seis tests de migraciones que ya no existen. Los disparadores que probaban siguen cubiertos en `ContractLifecycleIT` y `FinanceLifecycleIT`.

### Pendientes que deja la fase

- **Las bases anteriores no arrancan** hasta crearlas de nuevo o trasladarlas: pasos en [`database.md`](../database.md).
- **El administrador solo se crea solo en `dev`.** En producción hay que darle el rol a mano.
- **Ids sin clave foránea** (`bookings`, `tours`, `digital_passports`, `passport_stamps`, `user_artist_discovery`…): se dejan como estaban, porque
  añadirla cambia lo que pasa al borrar.
- **La siguiente migración es la V13.**

## Fase 19

Commits principales, todos en el frontend:

| Commit | Qué hace |
|---|---|
| `ec040a6`, `4cf8f0e`, `7546633` | Fuera los mocks de `app/api/v1`, los componentes sin uso y sus dependencias |
| `55aa75f`, `b1ff706`, `27489e3` | Duplicados unificados, redirecciones permanentes y notas en `docs/planning` |
| `c6ddade`, `ae7dc6d` | Tipos y ESLint estrictos, sin excepciones |
| `8abca5f` | `next/image` en toda la aplicación |
| `4f9b3d2` | Cliente de la API: un archivo por módulo, tipos en `lib/api/types` y `ApiError` |
| `339e8ba`, `5a28bfc` | Páginas públicas en el servidor y pantallas de carga, error y no encontrado |
| `dcec050`, `45f18a2`, `7887f8c`, `bf94169` | Carpetas por dominio, textos en español y documentación |

El backend no cambia. El mapa del frontend está en su README y las decisiones en su `docs/ARCHITECTURE.md`.

### Cómo queda

| | Antes | Ahora |
|---|---|---|
| Errores de tipos | 44, ignorados al compilar | 0, y bloquean la CI |
| ESLint | 37 errores y 26 avisos | 0, con `--max-warnings 0` y sin `eslint-disable` de hooks |
| Rutas simuladas | 102 | 0 |
| `components/ui` | 62 archivos | 13 |

### Cambios que se notan

- **`NEXT_PUBLIC_API_URL` es obligatoria.** Sin ella el frontend no arranca ni compila. Antes usaba el backend de Render.
- **Los filtros de `/tendencias` van en la dirección** (`?dias=`, `?min=`).
- **Sin conexión**, el error dice que no hay conexión en vez de «Failed to fetch».
- **Los enlaces de contratos y riders** no se indexan, y el del ADN musical lleva texto e imagen para compartir.
- **Vocabulario:** opción (hold), reservas (bookings), hora límite (curfew), aforo vendido (sell-through), acceso anticipado (early access).

### Lo que no se ha hecho, y por qué

- **Tipos generados desde OpenAPI:** el contrato no marca campos obligatorios ni nulos, y `SettlementResponse` y
  `ContractSummaryResponse` chocan porque hay dos clases con cada nombre. Detalle en `docs/TYPES.md` del frontend.
- **Perfiles de usuarios y de creadores en el servidor:** su API pide sesión, y el token solo existe en el navegador.
- **Funciones de `lib/api` sin pantalla:** se quedan, porque la ruta del backend existe.

### Pendientes que deja la fase

- **La privacidad del perfil no se ve bien:** `GET /users/me/dashboard` no manda `isPrivate`, así que Ajustes enseña siempre «pública». Falta el campo en el backend.
- **La portada por defecto da 404:** `arde-bogota_98.jpg_bmbxtw.png` (`application.yml`) no existe en Cloudinary.
- **Dependencias:** Next pasa a la 16.5.3 el mismo día y corrige la vulnerabilidad crítica. Quedan tres avisos (dos altos) de otras
  dependencias (`npm audit`). `eslint-config-next` sigue en la 16.2.2: la nueva trae reglas de React que señalan 42 sitios.
- **La imagen Docker del frontend usa Node 20** y el resto del proyecto, la 24.

## Fase 20

Commits principales, todos en el frontend:

| Commit | Qué hace |
|---|---|
| `3a6a3fe`, `448d60c`, `2868117` | Vitest y Testing Library en vez de `node --test`; tests de `lib/` y de los formularios |
| `77fa41b`, `215f8ce` | Recorridos con Playwright y axe contra el backend en Docker, con su propio workflow |
| `ce2ff50`, `6237648`, `9821e50` | Etiquetas, contraste AA, foco de teclado y repaso a 375 px |
| `c53ada8`, `7c74df3`, `e76fb4b` | Páginas legales, encuesta con antispam, metadatos, iconos, sitemap y PWA |
| `0b36693`, `479279b`, `9325a05`, `1f19a26` | Rendimiento de la landing y de Descubre |

El backend no cambia. Cómo se lanzan los recorridos está en `e2e/README.md` del frontend.

### Cómo queda

| | Resultado |
|---|---|
| Tests unitarios | 886. `lib/` al 98 % de líneas; la CI exige el 70 % |
| Recorridos e2e | Registro, compra, show, contrato y rider, y encuesta, más las pantallas de fan a 375 px |
| axe (WCAG 2.1 AA) | Sin faltas críticas ni serias en esas pantallas |
| Lighthouse móvil, landing | Rendimiento 98-99, accesibilidad 100, SEO 100 |
| Lighthouse móvil, `/descubre` con sesión | Rendimiento 89-91, accesibilidad 100, SEO 100 |

### Cambios que se notan

- **Encuesta:** pide aceptar la política de privacidad, limita los envíos por IP y, en producción sin `LANDING_SURVEY_WEBHOOK_URL`, avisa del fallo en vez de perder la respuesta.
- **Importes:** «1.500,50 €» se leía mal en el caché del artista. Corregido.
- **`/descubre` sin sesión** invita a entrar en vez de enseñar un error.
- **La app se puede instalar.** Sin conexión solo enseña un aviso: no guarda datos.
- **La imagen Docker del frontend usa Node 24**, como el resto del proyecto.

### Decisiones

- **Backend real en los e2e**, con una base de usar y tirar, en vez de red interceptada.
- **`next analyze` en vez de `@next/bundle-analyzer`:** el segundo solo funciona con webpack y el proyecto compila con Turbopack. Leaflet ya no estaba: el único mapa es Mapbox.
- **Plausible** para la analítica: no usa cookies y funciona igual en Vercel que en Docker ([ADR-008](../adr/ADR-008-despliegue-vercel-render.md)). Apagada sin `NEXT_PUBLIC_PLAUSIBLE_DOMAIN`.

### Pendientes que deja la fase

- **Datos `[COMPLETAR]`** en `lib/legal.ts` y en las tres páginas legales, y revisión de un abogado.
- **Vídeo y enlace de reserva** de la landing: `LANDING_CONFIG.videoSrc` y `callUrl`.
- **Columna nueva en la hoja de la encuesta** (`docs/LANDING_SURVEY_SHEETS.md`).
- **Borrar la cuenta:** no hay endpoint. La política de privacidad remite al correo.
- **El límite de la encuesta por IP** vive en memoria: con varias instancias, cada una cuenta por su lado.
- **La viabilidad figura como «opcional»** al crear un show, pero sin ella el backend no deja abrir la venta. **→ [decidido](#decisiones-de-producto-cerradas).**

## Fase 21

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `905322a1` | Swagger con portada, versión, contacto, cuatro grupos por área y ejemplos en 20 peticiones. Cada esquema tiene un nombre único |
| backend | `cba7ea34` | `architecture.md`, `modules.md`, 25 páginas en `features/` e índice de las ADR. Se borra `legacy-context.md` |
| backend | `7f8804e2` | `testing.md`, `deployment.md` ampliado y `CONTRIBUTING.md` |
| backend | `d8ee3127` | `README.md` de portada, `LICENSE` y `CHANGELOG.md` |
| backend | `08be38f7` | `DocumentationTest` |
| frontend | `9966098` | `ARCHITECTURE`, `DESIGN_SYSTEM`, `AUTH` y `TYPES` según el código, y `SCREENS.md` nuevo |
| frontend | `2d121d1` | `README.md`, `LICENSE`, `CHANGELOG.md` y versión `0.1.0-mvp` |

Ninguna ruta, campo ni código de estado cambia. En el contrato OpenAPI cambian los nombres de cinco esquemas que se pisaban entre módulos.

### Cómo queda

- **La documentación se comprueba sola:** `DocumentationTest` falla si una ruta o un código de error de `docs/features` no existe, si falta un módulo en `modules.md` o si un enlace entre documentos
  está roto. `OpenApiIT` falla si un endpoint no está documentado, un ejemplo no pasa la validación o dos esquemas se llaman igual.
- **Un sitio para cada cosa:** el flujo de negocio, en `docs/features`; el detalle técnico, en el README del módulo; el aspecto de la web, en `DESIGN_SYSTEM.md`, y qué enseña cada pantalla, en `SCREENS.md`.

### Decisiones

- **29 módulos, no 28:** se cuenta `expense`.
- **Licencia propietaria,** la opción por defecto. Los repositorios son públicos: el código se puede leer, pero no usar.
- **Insignia de cobertura fija** («≥ 70 %»), porque es lo que exige la CI. Enseñar la cifra real necesita un servicio externo, como Codecov.
- **Swagger sigue apagado en producción** ([`security.md`](../security.md)).

### Pendientes que deja la fase

- **Marcadores `[COMPLETAR]`:** titular en los dos `LICENSE`, GIF o vídeo en los dos `README.md`, y los de la fase 20 en `lib/legal.ts` y las páginas legales.
- **Descripción, web y temas** de los dos repositorios de GitHub: están vacíos y hay que ponerlos a mano.
- **Ningún caso de uso pasa un evento a `FINISHED`.** Por eso el historial de conciertos de un artista en su ficha del CRM sale vacío. Encontrado al documentar; no se ha tocado.
- **`main` no se actualiza desde marzo de 2026.** Hasta la primera publicación, la versión buena es `dev`, y no hay etiqueta `0.1.0-mvp`.

## Fase 22

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `d5588385` | Logs en JSON, Sentry, métricas de negocio y salud de los servicios externos |
| backend | `bb2c9156` | Copia y restauración de la base de datos |
| backend | `f7e79dd9` | `render.yaml`, despliegue tras los tests y etiqueta de versión |
| backend | `b706799d` | Demo de Barcelona y script para reiniciarla |
| frontend | `9161fb6` | Errores en Sentry sin datos personales |
| frontend | `198df89` | Despliegue en Vercel y etiqueta de versión |
| frontend | `d2a7be1` | La foto del artista se pide a Cloudinary |

Ninguna migración nueva: la siguiente sigue siendo la **V13**. Ningún contrato de la API cambia. `/actuator/health` responde 200 cuando falla un tercero, y antes 503.

### Cómo queda

- **Observabilidad:** [`observability.md`](../observability.md) y [ADR-009](../adr/ADR-009-observabilidad.md).
- **Despliegue, copias y demo:** [`deployment.md`](../deployment.md) y [ADR-008](../adr/ADR-008-despliegue-vercel-render.md). Está preparado y probado hasta donde se puede sin cuentas en Render y Vercel.

### Bugs encontrados

- **Corregido:** la ficha de Descubre, el buscador y las recomendaciones pedían la foto del artista con el id de Cloudinary, sin su dirección, y no se veía.
- **Sin tocar:** un fan recibe 403 al abrir una sala recomendada, porque `GET /venues/{id}` es solo para promotoras.

### Decisiones pendientes

- **Dónde se despliega.** Por defecto, Vercel y Render ([ADR-008](../adr/ADR-008-despliegue-vercel-render.md)). Se puede cambiar sin tocar el código.
- **Dónde se publica la demo.** Por defecto, en un servicio aparte que hace también de *staging*. En local funciona ya. **→ [decidido](#decisiones-de-producto-cerradas).**
- **Quién aprueba cada despliegue a producción.** Por defecto, nadie: basta con llevarlo a `main`. Se cambia en GitHub, en el entorno `production`. **→ [decidido](#decisiones-de-producto-cerradas).**

### Pendientes que deja la fase

- **Crear las cuentas y el dominio,** con los [pasos](../deployment.md#ponerlo-en-marcha). Hasta entonces los trabajos de despliegue se saltan.
- **Comprobar en Render** la IP que ve la API detrás de Cloudflare.
- **Las versiones de `main`:** la primera publicación necesita llevar `dev` a `main`, sin actualizar desde marzo de 2026.
- **Mapas de código en Sentry:** sin ellos, los errores del navegador salen con el código compilado. Hacen falta la cuenta y un token.
- **Un Prometheus que recoja las métricas** y sus alertas.
- **La demo no trae** PDF de contratos firmados ni dosieres en PDF.

## Fase 23

Resultado, métricas y deuda ordenada: [`final-review.md`](final-review.md).

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `fef6b5e3` | Consultar si la cuenta propia es privada |
| backend | `97460cc3` | Resumen de una sala para cualquier cuenta |
| backend | `2f63818b` | El inicio devuelve la ciudad y la descripción del perfil |
| backend | `d131b713`, `0649e8b3` | Una subida mal formada y un filtro vacío responden 400 y no 500 |
| backend | `16d114fe` | Sin email o clave no se crea el administrador inicial |
| backend | `eb5ec6e9` | Spring Boot 3.5.16 y librerías con parches |
| backend | `6b7ad62b` | Trivy cada semana y en cada pull request |
| frontend | `d7245f9` | Privacidad, perfil y sala recomendada |
| frontend | `a7af865` | Cabeceras de seguridad y política de contenido |
| frontend | `fce20fa`, `a2b736b` | Compartir en última hora y avisos cuando algo falla |
| frontend | `bf09369` a `6796ef9` | Los componentes de más de 300 líneas, repartidos en piezas |

Ninguna migración nueva: la siguiente sigue siendo la **V13**.

### Contratos de la API que cambian

- **Nuevos:** `GET /users/me/privacy` y `GET /venues/{id}/summary`.
- `GET /users/me/dashboard` añade la ciudad y la descripción.
- Una subida mal formada (`MALFORMED_REQUEST`) y un filtro con un valor vacío (`VALIDATION_FAILED`) responden 400. Antes, 500.

### Pendientes de otras fases que se cierran

- El ajuste de privacidad que no se podía leer, la portada por defecto que no existía y el 403 al abrir una sala recomendada.
- `ExternalClientsTest`, que fallaba a veces con el ordenador cargado.

### Pendientes que deja la fase

- **Publicar:** fusionar `dev` en `main` en los dos repositorios, etiquetar `v0.1.0-mvp` y crear las releases.
- La deuda conocida, en [`final-review.md`](final-review.md#deuda-técnica-conocida).

## Fase 24

Las pantallas que le faltaban a `logistics`: giras, viajes, hoteles, habitaciones y equipo. El backend no cambia: ni código, ni API, ni migraciones.

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| frontend | `5440ad7`, `f3d4c87` | Cliente de la API y reglas de la gira |
| frontend | `34eb956` | Las pantallas |
| frontend | `12b38f1` | Recorrido con navegador, del equipo al PDF |
| backend | `6d1813ac` | Una gira de ejemplo en la demo |

### Decisiones

- **La web saca a la persona de sus trayectos y habitaciones** antes de quitarla del grupo, porque el backend no lo hace.
- **Los viajes se escriben en hora de Madrid,** que es la que usa el libro de gira.
- **Las necesidades avisan** de que pueden ser datos de salud. No salen en el libro ni en el CSV.

### Pendientes que deja la fase

- **El libro solo trae los días con concierto:** la vuelta de una gira en un día libre no sale.
- No se puede borrar una gira ni un hotel, ni volver a dar de alta a alguien del equipo.
- El CSV para el hotel lleva las cabeceras en inglés.

## Revisión de Dinero

Los diez fallos encontrados al revisar gastos, cierre, liquidaciones y finanzas como lo harían una promotora y su gestoría. Añade las migraciones V17, V18 y V19: la siguiente
es la **V20**.

| Repositorio | Commit | Qué arregla |
|---|---|---|
| backend | `1b10c36`, `c416213` | El IVA de la entrada contaba como beneficio y entraba en el reparto con el artista. La comisión de venta que faltaba valía cero |
| backend | `e734e52` | Se aprobaba antes del concierto, no se podía corregir, anular perdía los plazos y no se veía lo pagado de más |
| backend | `bae20b6` | El resultado no miraba el cierre, ni las facturas emitidas, ni lo que cuesta un cancelado |
| backend | `ef8f71a` | La misma factura se podía apuntar dos veces |
| frontend | `04a751f` a `7c51905` | Las pantallas, con lo ya ganado aparte de lo que está por celebrar |

### Decisiones

- **10 % de IVA de serie,** el de los conciertos, también para los eventos que ya existían. Se cambia en cada uno.
- **La base de serie del porcentaje** es la taquilla sin IVA ni comisión de venta. El contrato puede decir otra.
- **Las liquidaciones ya hechas no se recalculan.**
- **Una factura repetida avisa, no se prohíbe:** dos proveedores pueden llamarse igual.

### Pendientes que deja la revisión

- Descontar también los derechos de autor (SGAE) antes de repartir, como piden algunos contratos.
- Corregir una liquidación ya pagada y marcar como recuperado un saldo a favor.
- El simulador de viabilidad no distingue si el precio lleva IVA.

## Módulos

Bloques de la checklist: **A** estructura · **B** arquitectura hexagonal · **C** fronteras · **D** persistencia · **E** API REST ·
**F** errores · **G** seguridad · **H** eventos y jobs · **I** tests · **J** documentación.

☐ pendiente · ◐ en curso · ☑ hecho

| Módulo | A | B | C | D | E | F | G | H | I | J |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `account` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `agenda` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `artist` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `booking` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `contract` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `curation` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `discovery` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `email` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `event` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `expense` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `finance` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `journal` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `logistics` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `musicdna` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `overview` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `passport` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `promoter` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `quotation` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `review` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `rider` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `setlist` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `show` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `social` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `supplier` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `tastemaker` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `ticket` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `trends` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `user` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |
| `venue` | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ | ☑ |

El plan partía de 28 módulos; con `expense` (gastos y cierre de producción, añadido en diciembre de 2026) son 29.
