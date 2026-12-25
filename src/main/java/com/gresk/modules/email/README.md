# Módulo email

Responsabilidad: leer el Gmail de cada promotora, decir de qué va cada correo y a qué producción pertenece, y preparar respuestas que solo salen si
ella las aprueba.

## Funcionalidades

Para la promotora:

- Conectar y desconectar su Gmail, ver si la conexión funciona y elegir la etiqueta de los correos que se leen.
- Ver su bandeja ya clasificada (rider, caché, horario, contrato, logística, liquidación, factura…) y cada conversación entera.
- Vincular un correo a una producción o a un evento, o marcarlo como general. El resto de la conversación le sigue.
- Revisar, corregir, aprobar o descartar los borradores que propone la IA, y contestar a mano con ficheros.
- Ver los ficheros de cada correo y de cada producción, darlos por buenos o rechazarlos, y descargarlos.
- Ver en qué punto está cada negociación: condiciones, cambios y lo que falta por cerrar.
- Confirmar el rider que la IA saca de un correo, escribirlo a mano y comparar versiones.

Para el resto de la plataforma: enviar correos desde el Gmail de la promotora o desde la cuenta de GresK, y revisar ficheros con el antivirus.

## Modelo de dominio

- **`EmailMessage`** (agregado): un correo recibido o enviado. Solo se clasifican los recibidos, y no se clasifica dos veces a la vez.
  - `EmailContent`: quién, a quién, asunto y texto. `EmailLink`: a qué pertenece (sin asignar, vinculado o general).
- **`EmailDraftReply`** (agregado): una respuesta propuesta. Aprobarla es la única forma de enviarla, y solo se puede aprobar una vez.
- **`EmailAttachment`** (agregado): un fichero. Uno bloqueado por seguridad ni se guarda ni se descarga; para aceptarlo, su correo tiene que
  estar en una producción.
- **`EmailRiderVersion`** (agregado): una versión del rider de un evento. La que propone la IA no vale hasta que se confirma.
- **`ThreadNegotiation`** (agregado): el resumen de una conversación.
- **`GmailAccount`** (agregado): el buzón conectado, la etiqueta que se lee, hasta dónde y el último fallo.
- `EmailEntityRecord`: un dato sacado de un correo.
- Servicios sin Spring: `RuleBasedClassifier`, `AttachmentClassifier`, `AttachmentPolicy` y `DraftGenerationService`.

```mermaid
stateDiagram-v2
    state "Correo recibido" as correo {
        [*] --> PENDING
        PENDING --> PROCESSING
        PROCESSING --> DONE
        PROCESSING --> FAILED: falla la IA (guarda el código)
        FAILED --> PROCESSING: al cumplirse la espera
        PROCESSING --> DEAD_LETTER: tercer fallo
        FAILED --> PENDING: reintentar
        DEAD_LETTER --> PENDING: reintentar
    }
```

```mermaid
stateDiagram-v2
    state "Borrador" as borrador {
        [*] --> PENDING_REVIEW
        PENDING_REVIEW --> APPROVED: la promotora aprueba
        PENDING_REVIEW --> DISCARDED
        APPROVED --> SENT: Gmail lo acepta
        APPROVED --> PENDING_REVIEW: falla el envío
    }
```

### Cómo se clasifica un correo

1. **Reglas**, sin coste.
2. **Ollama**, un modelo local, si las reglas no llegan al 85 % de seguridad. Si no responde, se sigue.
3. **Claude**, si aún hay dudas o si hay que sacar datos: riders, cambios, continuaciones, liquidaciones y facturas.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `StartGmailConnectionUseCase`, `CompleteGmailConnectionUseCase` | Promotora | Conecta su Gmail | — |
| `GetGmailAccountUseCase`, `DisconnectGmailUseCase` | Promotora | Estado de la conexión; la quita | — |
| `ListGmailLabelsUseCase`, `ChooseGmailLabelUseCase` | Promotora | Sus etiquetas de Gmail; elige cuál se lee | — |
| `SyncRecentEmailsUseCase` | Promotora | Lee ya los últimos mensajes | `EmailReceivedEvent`, `ThreadActivityEvent` |
| `HandleGmailNotificationUseCase` | Gmail | Lee lo nuevo de un buzón | Los mismos |
| `SyncMailboxesUseCase`, `RenewGmailWatchesUseCase` | Job | Lee todos los buzones; renueva los avisos | Los mismos; ninguno |
| `IngestEmailUseCase` | Sistema | Guarda un mensaje, una sola vez | `EmailReceivedEvent` o, si es enviado, `ThreadActivityEvent` |
| `ProcessEmailUseCase` | Evento | Clasifica y saca datos, borrador y propuesta de rider | `ThreadActivityEvent` |
| `RecoverPendingWorkUseCase` | Job | Retoma lo que se quedó a medias | `EmailReceivedEvent` |
| `ReprocessEmailUseCase` | Promotora | Vuelve a clasificar uno que falló | `EmailReceivedEvent` |
| `ListInboxUseCase`, `ListEventEmailsUseCase`, `GetEmailUseCase`, `GetEmailThreadUseCase`, `GetEventEmailSummaryUseCase` | Promotora | Consultas | — |
| `LinkEmailUseCase` | Promotora | Vincula o desvincula | — |
| `ReplyToEmailUseCase` | Promotora | Contesta | `ThreadActivityEvent` |
| `ListPendingDraftsUseCase`, `GetDraftUseCase`, `EditDraftUseCase`, `DiscardDraftUseCase` | Promotora | Borradores | — |
| `ApproveDraftReplyUseCase` | Promotora | Aprueba y envía | `ThreadActivityEvent` |
| `ListEmailAttachmentsUseCase`, `ListShowDocumentsUseCase`, `ReviewEmailAttachmentUseCase`, `GetAttachmentDownloadUrlUseCase` | Promotora | Ficheros | — |
| `SummarizeThreadUseCase` | Evento, promotora | Resume la negociación con la IA | — |
| `GetEmailNegotiationUseCase`, `ListShowNegotiationsUseCase` | Promotora | Negociaciones | — |
| `GetActiveRiderUseCase`, `ListRiderVersionsUseCase`, `GetRiderVersionUseCase`, `SaveRiderVersionUseCase`, `ConfirmRiderVersionUseCase` | Promotora | Rider de un evento | — |

## API REST

Todas las rutas son para el rol `PROMOTER`, salvo las dos públicas. Lo de otra promotora responde 404.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/email/gmail/status` | Estado de la conexión y último fallo |
| GET | `/api/v1/email/gmail/connect` | Dirección de Google para dar permiso |
| GET | `/api/v1/email/gmail/callback` | **Pública.** Vuelta de Google; siempre redirige a los ajustes |
| DELETE | `/api/v1/email/gmail/disconnect` | Desconectar |
| GET | `/api/v1/email/gmail/labels` | Las etiquetas que ha creado en Gmail |
| PUT | `/api/v1/email/gmail/label` | Elegir la de los correos que se leen |
| POST | `/api/v1/email/gmail/sync-now` | Leer ya los últimos mensajes con la etiqueta |
| POST | `/api/v1/email/gmail/webhook` | **Pública.** Avisos de Gmail, con el JWT de Google |
| GET | `/api/v1/promoters/me/emails` | Bandeja, paginada |
| GET | `/api/v1/promoters/me/emails/{emailId}` | Un correo |
| GET | `/api/v1/promoters/me/emails/{emailId}/thread` | Su conversación, paginada |
| PATCH, DELETE | `/api/v1/promoters/me/emails/{emailId}/link` | Vincular; desvincular |
| POST | `/api/v1/promoters/me/emails/{emailId}/reply` | Contestar, en JSON o con ficheros |
| POST | `/api/v1/promoters/me/emails/{emailId}/reprocess` | Volver a clasificar |
| GET | `/api/v1/promoters/me/emails/{emailId}/attachments` | Sus ficheros |
| GET | `/api/v1/promoters/me/emails/{emailId}/negotiation` | Su negociación; 204 si no hay |
| POST | `/api/v1/promoters/me/emails/{emailId}/negotiation/refresh` | Volver a resumirla |
| GET | `/api/v1/promoters/me/events/{eventId}/emails` | Correos de un evento, paginados |
| GET | `/api/v1/promoters/me/events/{eventId}/emails/summary` | Resumen del evento |
| GET, PUT | `/api/v1/promoters/me/events/{eventId}/rider` | Rider que vale; escribir uno |
| GET | `/api/v1/promoters/me/events/{eventId}/rider/versions` | Versiones, paginadas |
| GET | `/api/v1/promoters/me/events/{eventId}/rider/versions/{versionId}/diff` | Qué cambia |
| POST | `/api/v1/promoters/me/events/{eventId}/rider/versions/{versionId}/confirm` | Dar por buena una propuesta |
| GET | `/api/v1/promoters/me/drafts` | Borradores por revisar, paginados |
| GET, PUT, DELETE | `/api/v1/promoters/me/drafts/{draftId}` | Ver, corregir, descartar |
| POST | `/api/v1/promoters/me/drafts/{draftId}/approve` | Aprobar y enviar |
| GET | `/api/v1/promoters/me/shows/{showId}/{documents, negotiations}` | Ficheros y negociaciones de una producción, paginados |
| GET | `/api/v1/promoters/me/attachments/{attachmentId}/download-url` | Enlace de 5 minutos |
| PATCH | `/api/v1/promoters/me/attachments/{attachmentId}/review` | Aceptar o rechazar |

## Integración con otros módulos

- **Ofrece** `PromoterMailboxApi`: enviar desde el Gmail de la promotora (`contract`, `rider`).
  `AttachmentScreeningApi`: antivirus y formato (`contract`, `expense`). `EmailAttachmentApi`: nombre y descarga de un fichero (`expense`).
  `EmailDirectoryApi`: los correos en una línea, sin su contenido, y el texto de uno (`overview`).
- **Publica** `EmailReceivedEvent` y `ThreadActivityEvent`, y él mismo los escucha después del commit y en segundo plano.
- **Usa** `EventApi` y `ShowApi` para comprobar de quién es lo que se vincula.
- Los avisos desde la cuenta de GresK (`artist`) no son de este módulo: los envía `shared`, con `SystemEmailPort`.
- Cuenta los correos clasificados y fallidos, y los errores de Claude ([métricas](../../../../../../../docs/observability.md#métricas)).

## Persistencia

`email_messages`, `email_entities`, `email_rider_versions`, `email_draft_replies` y `promoter_gmail_tokens`, `email_attachments`,
`thread_negotiations` y `ai_usage` (V9). Todos los agregados tienen `version`.

- Un mensaje de Gmail es único por promotora: dos pueden recibir el mismo.
- `last_error` es un código: `AI_UNAVAILABLE`, `AI_BAD_RESPONSE`, `AI_LIMIT_REACHED` o `UNEXPECTED`.
- `idx_email_messages_to_process` es parcial: solo tiene los correos por clasificar.

## Adaptadores externos

| Servicio | Variables | Si falla |
|---|---|---|
| Gmail (leer, enviar) | `GMAIL_CLIENT_ID`, `GMAIL_CLIENT_SECRET`, `EMAIL_TOKEN_ENCRYPTION_KEY` | La posición no avanza y se vuelve a leer a los 15 minutos. Al enviar, el borrador vuelve a revisión. Si Google retira el permiso, la cuenta pasa a `EXPIRED` |
| Pub/Sub (avisos) | `GMAIL_PUBSUB_TOPIC`, `GMAIL_PUBSUB_AUDIENCE`, `GMAIL_PUBSUB_SERVICE_ACCOUNT` o `GMAIL_PUBSUB_TOKEN` | Queda la lectura cada 15 minutos |
| Ollama | `OLLAMA_BASE_URL`, `OLLAMA_MODEL` | Se pasa a Claude |
| Claude | `ANTHROPIC_API_KEY`, `CLAUDE_MODEL`, `AI_DAILY_TOKENS_PER_PROMOTER` | El correo se ve con lo que digan las reglas y Ollama, y se vuelve a intentar. Al tercer fallo espera a la promotora |
| ClamAV | `MALWARE_SCAN_PROVIDER`, `CLAMAV_HOST`, `CLAMAV_PORT` | El fichero no se da por bueno |
| S3 | `S3_*` | El fichero se pide otra vez en la siguiente lectura |

Ninguna llamada va dentro de una transacción. Tiempos, reintentos y circuit breakers:
[`external-clients.md`](../../../../../../../docs/engineering/external-clients.md).

### Qué correos se leen

Solo las conversaciones con la etiqueta de Gmail que elige la promotora. **Hasta que la elige no se lee ninguno.**

- Entra un mensaje si lleva la etiqueta, si la lleva otro de su conversación (sus respuestas, por ejemplo) o cuando ella se la pone.
- De los demás solo se miran sus etiquetas y las de su conversación: ni el remitente, ni el asunto ni el texto.
- El permiso de Google es para todo el buzón, porque Google no ofrece uno por etiqueta. El límite lo pone este código (`GmailMailboxAdapter`).
- Quitar la etiqueta o cambiarla no borra lo que ya se había leído.

### Qué se manda a Anthropic

De lo que se ha leído, a Claude van los correos recibidos que llegan a la tercera capa y las conversaciones
de dos mensajes o más, o de uno si está vinculado, con lo que ha contestado la promotora:

- **Al clasificar:** el nombre del remitente y el dominio de su dirección, el asunto, los nombres de los ficheros y los primeros 4.000 caracteres.
- **Al resumir:** el asunto, los últimos 15 mensajes, con 3.000 caracteres de cada uno, y las condiciones que ya se conocían. De cada mensaje se
  dice si es de la promotora o de la otra parte, no de quién.

**No se manda** la dirección completa del remitente, los destinatarios, el contenido de los ficheros, los tokens ni datos de la cuenta. El texto va
tal cual: si alguien escribe su teléfono o firma con sus datos, van incluidos.

### Lo que dice un correo no decide nada

- El texto va entre marcas que las instrucciones declaran no fiables, y se quitan las que traiga el propio correo.
- La respuesta de la IA se lee como datos: solo se aceptan los campos y valores previstos, y no puede llamar a nada.
- Lo que propone es un borrador, una versión de rider sin confirmar o un resumen. Enviar, confirmar y aceptar lo hace una persona.
- No hay borrador para contratos, cambios, liquidaciones ni facturas. Es una regla del código, no del prompt.

## Jobs programados

| Job | Cuándo | Por qué es idempotente |
|---|---|---|
| `email-recover-pending` | Cada 30 s | Cada correo se reserva antes de clasificarlo |
| `email-poll-mailboxes` | Cada 15 min | Sigue desde la última posición y un mensaje repetido no se guarda |
| `email-renew-watches` | Cada 6 h | Solo toca los avisos que faltan o caducan en dos días |

Van por intervalos, no por hora, y con ShedLock.

## Tests

- Dominio: un test por agregado y servicio, con todas las transiciones.
- Casos de uso con los puertos en memoria: `ProcessEmailServiceTest`, `GmailSyncTest`, `OutgoingRepliesTest`, `AttachmentServicesTest`,
  `SummarizeThreadServiceTest`, `LinkEmailServiceTest`.
- Servicios externos simulados: `GmailAdaptersTest`, `ClaudeAdaptersTest`, `ClamAvMalwareScannerTest`, `PubSubPushVerifierTest`.
- Web: `EmailControllersTest`, `GmailControllersTest`.
- Integración con PostgreSQL: `EmailApiIT` y `EmailEngineIT` (conectar, recibir dos veces el mismo aviso, clasificar, aprobar).

```bash
./mvnw test -Dtest='com.gresk.modules.email.**'
```

## Decisiones y limitaciones conocidas

- **Envío sin respuesta.** Si Gmail tarda más de 20 segundos no se sabe si el correo salió. El borrador vuelve a revisión y, si se aprueba otra vez,
  puede llegar repetido.
- **El límite de IA se mira antes de cada llamada**, así que la última del día puede pasarse. Se renueva a las 00:00 de Madrid.
- **Los permisos de Google a medias** (`state`) están en memoria: con varias instancias, la vuelta tiene que llegar a la misma.
- **Si Gmail ya no guarda el historial**, se leen los últimos 50 mensajes; lo anterior no se recupera.
- **Un mensaje que falla siempre** deja la cuenta en `MESSAGES_PENDING` y se pide otra vez cada 15 minutos.
- **Dos riders:** el de este módulo son los datos sacados de los correos de un evento. El documento que se redacta y se envía es de `rider`.
