# Seguridad

Cómo se identifica a las personas, qué puede hacer cada una, qué queda abierto y por qué, y qué hacer si algo falla.
Lo que depende del despliegue está en [`deployment.md`](deployment.md).

## Sesiones

| | Access token | Refresh token |
|---|---|---|
| Qué es | JWT firmado (HMAC) con `iss`, `aud`, `sub` (id de cuenta), `roles`, `jti` y `exp` | Valor aleatorio de 256 bits |
| Duración | 15 min (`JWT_ACCESS_TOKEN_TTL`) | 30 días sin usarse (`REFRESH_TOKEN_TTL`) |
| Cómo viaja | En el cuerpo al entrar; después, cabecera `Authorization` | Cookie `gresk_refresh`: `HttpOnly; Secure; SameSite=Lax; Path=/api/v1/auth` |
| Dónde vive | Memoria del navegador | Navegador; en `refresh_tokens`, solo su SHA-256 |

- **Rotación**: cada `POST /auth/refresh` gasta el token y entrega otro de la misma *familia* (un inicio de sesión en un
  dispositivo). Si llega uno ya gastado, alguien lo ha copiado: se cierra la familia entera. La cuenta se bloquea en la
  base de datos durante la operación, así que de dos usos simultáneos solo vale uno.
- **Cierre**: `POST /auth/logout` cierra la familia; `POST /auth/logout-all`, todas las de la cuenta. Suspender una cuenta
  también las cierra.
- **Lo que tarda en notarse**: un access token ya emitido vale hasta que caduca, 15 minutos como mucho. No hay lista de
  revocados.
- **Al arrancar** se comprueba `JWT_SECRET`: con menos de 256 bits la aplicación no arranca.
- **Limpieza**: un job diario borra las sesiones caducadas.
- **CSRF**: el access token va en una cabecera que otra web no puede poner, y la cookie no se manda en un POST desde otro
  sitio (`SameSite=Lax`). Por eso no hay token CSRF.

### Estados de la cuenta

| Estado | Entrar | Renovar |
|---|---|---|
| `ACTIVE` | Sí | Sí |
| `PENDING` (promotora sin aprobar) | 403 `ACCOUNT_PENDING_APPROVAL` | 401 |
| `SUSPENDED` | 403 `ACCOUNT_SUSPENDED` | 401 y se cierran sus sesiones |
| `DELETED` | 401, como si no existiera | 401 |

Una promotora pendiente no tiene ningún token, así que solo puede hacer lo que haría sin cuenta. El motivo del 403 se
da únicamente a quien ha acertado la contraseña; si falla, la respuesta y el tiempo son los mismos exista o no la cuenta.

**Riesgo aceptado: `GET /auth/check-email` dice si un email tiene cuenta.** Está para avisar en el formulario antes de
rellenarlo entero, y el propio registro revela lo mismo al responder 409. Quitarlo exigiría confirmar el email antes de
crear la cuenta, que GresK todavía no hace. A cambio hay un límite de 30 consultas por minuto e IP: sirve para comprobar
un email suelto, no para recorrer una lista grande. Se revisará cuando el registro verifique el email.

### Contraseñas

Mínimo 10 caracteres y máximo 72 bytes (BCrypt ignora el resto). Se rechazan las comunes
(`security/common-passwords.txt`), también con cifras al final o letras cambiadas, las de menos de cuatro caracteres
distintos y las que contienen el nombre del email. Se guardan con BCrypt de coste 12; las anteriores, con coste menor,
se actualizan al entrar. La norma se aplica en el registro: quien ya tenía una contraseña corta puede seguir entrando.

## Roles

| Rol | Quién | Qué ve |
|---|---|---|
| `USER` | Fan | Su perfil, sus entradas, su diario y lo público |
| `PROMOTER` | Promotora aprobada | Lo suyo: producciones, artistas, contratos, emails, finanzas |
| `ADMIN` | Equipo de GresK | Aprobación de cuentas, moderación y Actuator |

Cada endpoint declara su rol con `@PreAuthorize`, y los que tocan datos de alguien comprueban además que sean suyos.
`EndpointSecurityInventoryTest` falla si uno no lo declara o si aparece uno público que no esté en su lista.

## Endpoints públicos

| Endpoint | Por qué es público | Qué lo protege |
|---|---|---|
| `POST /auth/register/user`, `/register/promoter` | Crear la cuenta | Límite por IP y email |
| `POST /auth/login` | Entrar | Límite por IP y email |
| `GET /auth/check-email` | Avisar en el formulario de registro | Límite por IP |
| `POST /auth/refresh`, `/auth/logout` | El access token puede haber caducado | La cookie |
| `GET /email/gmail/callback`, `/agenda/calendar-sync/{provider}/callback` | Vuelta de Google y Microsoft, sin cabecera | `state` de un solo uso |
| `POST /email/gmail/webhook` | Avisos de Gmail | JWT de Google o token compartido |
| `POST /agenda/calendar-sync/webhook/*` | Avisos de calendario | Secreto de cada canal o suscripción |
| `GET /events`, `/events/last-minute`, `/events/{id}` | Catálogo | Un borrador solo lo ve su promotora; para el resto, 404 |
| `GET /events/{id}/early-access` | La ficha dice si está en venta anticipada | Solo el nivel, el cupo y cuántos canjes quedan |
| `GET /tendencias/**` (salvo `admin`) | Clasificaciones y crónicas | Solo datos agregados o ya publicados; ni reseñas ocultas ni artistas que no quieren salir. Máximo 100 filas, en caché |
| `GET /music-dna/cards/{token}`, `POST …/shares` | Tarjeta para redes sociales | Token opaco; ni la respuesta ni la dirección de la imagen identifican a la persona. Límite por IP, y compartir cuenta una vez por canal y día |
| `GET /contracts/public/{token}` | La otra parte lee el contrato sin cuenta | Token, caducidad y revocación; nunca borradores ni anulados |
| `GET /riders/{id}/public/{token}` | La sala lee el rider sin cuenta | Token, caducidad y revocación; sin ids de cuentas ni datos internos |
| `GET /public/epk/{token}` | Dosier de prensa enviado por email | Token, caducidad y revocación |
| `GET /actuator/health/liveness`, `/readiness` | Comprobaciones del despliegue | Solo dicen si está en marcha |
| `GET /actuator/prometheus` | Lo lee un servicio de métricas, sin cuenta | `METRICS_TOKEN`, de 32 caracteres o más, comparado en tiempo constante; solo abre esa ruta. Sin él, solo `ADMIN` |
| `GET /v3/api-docs/**`, `/swagger-ui/**` | Documentación en local | Desactivados en `prod` |

**Datos personales en enlaces compartidos.** El contrato incluye los que figuran en el propio documento (nombre, NIF,
dirección y firmantes de las partes) y el rider, los del equipo técnico. Es lo que se quiere compartir, y solo lo ve quien
tiene el enlace. El email de las partes no se envía. Ningún otro endpoint público devuelve datos personales.

## Webhooks

- **Gmail (Pub/Sub)**: con `GMAIL_PUBSUB_AUDIENCE` se exige el JWT de Google en `Authorization` y se comprueban firma,
  emisor, caducidad, audiencia y cuenta de servicio (`GMAIL_PUBSUB_SERVICE_ACCOUNT`). Sin audiencia vale el token
  compartido `GMAIL_PUBSUB_TOKEN`. Sin ninguno, se rechaza todo.
  Un aviso repetido no hace nada la segunda vez, y ninguno trae el correo: solo dice que hay que ir a leerlo a Gmail.
- **Google Calendar y Outlook**: el secreto que se generó al crear el canal (`X-Goog-Channel-Token`) o la suscripción
  (`clientState`). En Outlook, un aviso con varias notificaciones se acepta si alguna es válida, y solo se atienden esas.
- Las comparaciones son de tiempo constante (`Secrets.matches`). Si falla, 401 `INVALID_WEBHOOK_CREDENTIALS`. La
  sincronización va en segundo plano, después de responder.

## Cabeceras y CORS

| Cabecera | Valor |
|---|---|
| `Strict-Transport-Security` | `max-age=31536000 ; includeSubDomains` (solo por HTTPS) |
| `X-Content-Type-Options` | `nosniff` |
| `X-Frame-Options` | `DENY` |
| `Referrer-Policy` | `no-referrer` |
| `Content-Security-Policy` | `default-src 'none'; frame-ancestors 'none'`. Swagger UI tiene la suya |

La web pone las suyas en `lib/security-headers.ts` del frontend: su CSP solo deja hablar con esta API, Mapbox, Plausible,
Spotify (reproductor) y Sentry, y nadie puede incrustarla.

CORS acepta solo los orígenes de `GRESK_CORS_ALLOWED_ORIGINS`, sin comodines, con credenciales y con una lista cerrada de
métodos y cabeceras.

## Límites

### Peticiones que llegan

En `gresk.rate-limit.rules`. Al pasarse, 429 `TOO_MANY_REQUESTS` con `Retry-After`.

| Regla | Clave | Límite |
|---|---|---|
| `login-ip` / `login-email` | IP / email | 30 por minuto / 10 cada 15 min |
| `register-ip` / `register-email` | IP / email | 20 por hora / 5 por hora |
| `check-email-ip` | IP | 30 por minuto |
| `session-ip` (renovar y cerrar) | IP | 120 por minuto |
| `card-share-ip` | IP | 30 por minuto |
| `webhook-ip` | IP | 600 por minuto |

`RateLimits` usa los `RateLimiter` de Resilience4j, uno por clave. El recuento está en la memoria de cada instancia: con
varias, el límite real se multiplica, y al reiniciar empieza de cero. Con más de una habrá que llevarlo a Redis o al proxy.

Los otros dos usos de `RateLimiter` (`claudeApi` y `musicbrainz`) limitan las llamadas que
**hacemos** a otros servicios y se configuran en `resilience4j.ratelimiter`
([`external-clients.md`](engineering/external-clients.md)).

### Tamaño y tipo de los ficheros

| Qué | Máximo | Tipos |
|---|---|---|
| Cuerpos que no son multipart | 1 MB | — |
| Avatar y logo | 5 MB | JPG, PNG, WebP, GIF, HEIC, AVIF |
| Cartel y foto de artista | 10 MB | Los mismos |
| Fotos y vídeos del diario | 25 MB | Los mismos; MP4, MOV, WebM |
| Dosier (EPK) | 25 MB | Documentos, imágenes, SVG, EPS y AI |
| Adjuntos de email | 25 MB | Lista de `AttachmentPolicy`, con antivirus |

El tipo se comprueba por el contenido (`ContentSniffer`), no por el nombre ni el `Content-Type`. Demasiado grande, 413;
contenido que no corresponde, 422.

## Datos sensibles

- **Logs**: se escriben ids, no personas. Además, `logback-spring.xml` tapa emails (`l***@example.com`), tokens y la llave
  de los enlaces compartidos en mensajes y trazas. Los errores de base de datos no incluyen el SQL. En `prod`, la cuenta sale
  como un seudónimo ([`observability.md`](observability.md#logs)).
- **Sentry**: recibe errores sin usuario, IP, cookies ni contenido de las peticiones ([detalle](observability.md#errores-sentry)).
- **Tokens OAuth** de Gmail, Google Calendar y Outlook: cifrados en la base de datos con AES-256-GCM y un IV por valor. Las
  claves son `EMAIL_TOKEN_ENCRYPTION_KEY` y `CALENDAR_TOKEN_ENCRYPTION_KEY`. Sin ellas se usa una temporal y las conexiones
  se pierden al reiniciar.
- **Pagos**: el proveedor actual es simulado y no recibe datos de tarjeta.

### Cambiar una clave de cifrado

No se guarda con qué clave se cifró cada valor, así que no pueden convivir dos: hay que volver a conectar las cuentas.

1. Genera la nueva: `openssl rand -base64 32`.
2. Avisa a las promotoras de que tendrán que conectar otra vez Gmail o su calendario.
3. Para el backend, cambia la variable y borra lo cifrado con la anterior: las filas de `promoter_gmail_tokens` (email) o de
   `calendar_sync_accounts` (calendario). Haz antes una copia de seguridad.
4. Arranca. Si la clave se ha filtrado, revoca además los permisos en Google Cloud y Microsoft Entra: quien tenga los tokens
   podría seguir usándolos.

### Cambiar `JWT_SECRET`

Cambia la variable y reinicia. Los access tokens dejan de valer, pero las sesiones continúan: el navegador renueva con su
cookie. Si lo que se quiere es echar a todo el mundo, hay que cerrar también las sesiones (abajo).

## Inteligencia artificial

La usa el módulo [`email`](../src/main/java/com/gresk/modules/email/README.md) para clasificar correos, proponer respuestas y resumir negociaciones.

**Qué sale hacia Anthropic.** Solo se leen las conversaciones con la etiqueta de Gmail que elige la promotora; sin etiqueta, ninguna. Lo personal
queda fuera mientras no la lleve.

| Para qué | Se manda | No se manda |
|---|---|---|
| Clasificar un correo, si no bastan las reglas y el modelo local | Nombre del remitente y dominio de su dirección, asunto, nombres de los ficheros y los primeros 4.000 caracteres | Dirección completa, destinatarios, contenido de los ficheros |
| Resumir una conversación | Asunto, los últimos 15 mensajes (3.000 caracteres de cada uno), recibidos y enviados, y las condiciones ya conocidas | Nombre y dirección de quien escribe |

El texto no se limpia: los teléfonos, firmas o importes que contenga van incluidos. Anthropic es un encargado del tratamiento y tiene que constar en
la política de privacidad. Sin `ANTHROPIC_API_KEY` no se manda nada. Con Ollama en local, el texto no sale del servidor.

**Un correo no puede provocar una acción** (*prompt injection*):

- Va entre marcas que las instrucciones declaran no fiables, y las que traiga el correo se quitan. Esto ayuda, pero no es la protección.
- La protección es que la IA no tiene herramientas. Su respuesta se lee como datos y solo puede dejar un borrador, una versión de rider sin
  confirmar o un resumen. Enviar, confirmar y aceptar exigen una petición de la promotora.
- Para contratos, cambios, liquidaciones y facturas no se guarda ningún borrador, lo proponga o no la IA.

**Coste:** `AI_DAILY_TOKENS_PER_PROMOTER` limita lo que gasta cada promotora al día. Así, llenar un buzón de correos no gasta sin fin.

## Dependencias

La CI rechaza un pull request que añada una dependencia con una vulnerabilidad alta o crítica, y cada lunes Trivy repasa lo
que ya hay. En el `pom.xml` están las versiones que se adelantan a las de Spring Boot por seguridad: al subir Boot, se quita
cada una que ya no haga falta.

Quedan diez avisos altos o críticos **sin parche para Spring Boot 3.5**. Están en `.trivyignore` porque GresK no usa lo que
los hace peligrosos:

| Aviso | Qué haría falta | En GresK |
|---|---|---|
| CVE-2026-47884 | Vistas `XsltView` | Es una API: no hay vistas |
| CVE-2026-47890, CVE-2026-59313 | Server-Sent Events | No hay ninguno |
| CVE-2026-47889, CVE-2026-47892, CVE-2026-47893 | Un servidor WebFlux | El servidor es MVC en Tomcat; WebFlux solo llega con el cliente de Ollama |
| CVE-2026-59282 | Enlazar parámetros a objetos con listas (`@ModelAttribute`) | Todo entra por JSON con `@RequestBody` |
| CVE-2026-59414 | Reglas con `EndpointRequest` o `PathRequest` | Las reglas van por ruta y lo no declarado exige sesión |
| CVE-2026-59284 | `/actuator/env` abierto a escritura | En producción solo se exponen `health` y `prometheus` |
| CVE-2026-142242 | Aceptar tokens cifrados (JWE) | El lector solo tiene clave de firma |

La solución de fondo es pasar a Spring Boot 4: la 3.5 ya no recibe parches públicos para ellos.

## Respuesta a incidentes

| Qué ha pasado | Qué hacer primero |
|---|---|
| Cuenta robada | Suspenderla desde administración: cierra sus sesiones |
| `JWT_SECRET` filtrado | Cambiarlo ya: con él se firman tokens de cualquier cuenta, también de administración |
| Base de datos filtrada | Cambiar su contraseña y cerrar todas las sesiones. Los refresh tokens están en hash y las contraseñas en BCrypt; revisar qué datos personales había |
| Clave de cifrado OAuth filtrada | «Cambiar una clave de cifrado», incluida la revocación en Google y Microsoft |
| Enlace compartido en malas manos | Revocarlo desde el contrato, el rider o el dosier |
| Clave de un proveedor filtrada | Revocarla en su panel y poner la nueva |

Cerrar todas las sesiones: `UPDATE refresh_tokens SET revoked_at = now() WHERE revoked_at IS NULL;`. Los access tokens ya
emitidos siguen valiendo hasta 15 minutos, salvo que se cambie también `JWT_SECRET`.

Después: buscar en los logs por `traceId` y por cuenta, anotar qué pasó y cuándo, y valorar con asesoría legal si hay que
notificarlo. El RGPD da 72 horas para avisar a la autoridad de control (en Cataluña y en el sector privado, la AEPD) si hay
riesgo para las personas.

**Pendiente antes de producción.** El historial público de este repositorio contiene un `JWT_SECRET` y una contraseña de
PostgreSQL que estuvieron en `application.yml`. Hay que darlos por filtrados: el entorno de producción debe tener valores
nuevos, y cualquier entorno que aún use los antiguos tiene que cambiarlos. Borrarlos del historial no basta.

## Qué falta

- Recuperar la contraseña y verificar el email: no existen.
- Segundo factor para `ADMIN`.
- Límites compartidos entre instancias.
