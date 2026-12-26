# Email inteligente con IA

GresK lee los correos que la promotora marca con una etiqueta en su Gmail, dice de qué va cada correo y a qué producción pertenece, y propone respuestas. **Nada sale sin que una persona lo apruebe.**

```mermaid
sequenceDiagram
    actor P as Promotora
    participant G as Gmail
    participant E as email
    participant O as Ollama
    participant C as Claude
    participant DB as PostgreSQL
    G->>E: aviso (Pub/Sub) o lectura cada 15 minutos
    E->>G: mensajes nuevos con la etiqueta elegida
    E->>DB: correo en PENDING
    E--)E: EmailReceivedEvent
    E->>E: 1. reglas, sin coste
    opt menos del 85 % de seguridad
        E->>O: 2. modelo local
    end
    opt sigue en duda o hay datos que sacar
        E->>C: 3. Claude, si queda cupo del día
    end
    E->>DB: tipo, datos y borrador
    E--)E: ThreadActivityEvent (resumen de la negociación)
    P->>E: GET /promoters/me/drafts
    P->>E: POST /promoters/me/drafts/{draftId}/approve
    E->>G: enviar, fuera de la transacción
    alt Gmail lo acepta
        E->>DB: borrador en SENT
    else falla
        E->>DB: vuelve a PENDING_REVIEW
    end
```

## Módulos

- [`email`](../../src/main/java/com/gresk/modules/email/README.md): la bandeja, la clasificación, los borradores y los ficheros.
- [`show`](../../src/main/java/com/gresk/modules/show/README.md): la producción a la que pertenece un correo.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): el concierto al que pertenece.
- [`overview`](../../src/main/java/com/gresk/modules/overview/README.md): propone la producción de cada correo y junta los que están sin asignar.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /email/gmail/connect` | Promotora | Empezar a conectar Gmail |
| `GET /email/gmail/callback` | Cualquiera | Vuelta de Google |
| `GET /email/gmail/status` | Promotora | ¿Está conectado mi Gmail? |
| `GET /email/gmail/labels` | Promotora | Las etiquetas de mi Gmail |
| `PUT /email/gmail/label` | Promotora | Elegir qué correos lee GresK |
| `POST /email/gmail/sync-now` | Promotora | Leer ya los últimos correos |
| `DELETE /email/gmail/disconnect` | Promotora | Desconectar Gmail |
| `POST /email/gmail/webhook` | Cualquiera | Recibir un aviso de correo nuevo |
| `GET /promoters/me/emails` | Promotora | Mi bandeja |
| `GET /promoters/me/emails/{emailId}` | Promotora | Un correo, con su texto |
| `GET /promoters/me/emails/{emailId}/thread` | Promotora | La conversación de un correo |
| `PATCH /promoters/me/emails/{emailId}/link` | Promotora | Asignar un correo |
| `GET /promoters/me/emails/{emailId}/suggested-shows` | Promotora | Producciones sugeridas para un correo |
| `POST /promoters/me/emails/{emailId}/reply` | Promotora | Contestar a un correo |
| `POST /promoters/me/emails/{emailId}/reprocess` | Promotora | Volver a clasificar un correo que falló |
| `GET /promoters/me/drafts` | Promotora | Los borradores por revisar |
| `PUT /promoters/me/drafts/{draftId}` | Promotora | Cambiar el texto de un borrador |
| `POST /promoters/me/drafts/{draftId}/approve` | Promotora | Aprobar un borrador y enviarlo |
| `DELETE /promoters/me/drafts/{draftId}` | Promotora | Descartar un borrador |
| `GET /promoters/me/emails/{emailId}/negotiation` | Promotora | La negociación de la conversación de un correo |
| `GET /promoters/me/emails/{emailId}/attachments` | Promotora | Los adjuntos de un correo |
| `GET /promoters/me/attachments/{attachmentId}/download-url` | Promotora | Enlace para descargar un adjunto |
| `PATCH /promoters/me/attachments/{attachmentId}/review` | Promotora | Aceptar o rechazar un adjunto |
| `GET /promoters/me/events/{eventId}/rider` | Promotora | El rider del evento |
| `POST /promoters/me/events/{eventId}/rider/versions/{versionId}/confirm` | Promotora | Dar por buena una versión que ha propuesto la IA |

## Reglas

- **Solo entran las conversaciones con la etiqueta de Gmail elegida.** Sin elegirla no se lee nada; lo que no la lleva no se abre.
- **Tres capas:** reglas, Ollama y Claude. Claude se usa si aún hay dudas o si el correo es un rider, un cambio, una continuación, una liquidación o una factura.
- **Borradores** solo para riders, cachés, horarios y confirmaciones. Es una regla del código, no del prompt.
- **Presupuesto de IA:** 300.000 tokens al día por promotora (`AI_DAILY_TOKENS_PER_PROMOTER`), que se renuevan a las 00:00 de Madrid.
- **Lo que dice un correo no decide nada:** el texto se marca como no fiable y la respuesta de la IA solo puede rellenar campos previstos.
- **Reintentos:** tres. Después el correo queda en `DEAD_LETTER` y se puede volver a intentar a mano.
- **Ficheros:** pasan por el antivirus; uno bloqueado ni se guarda ni se descarga.
- **Qué se manda a Anthropic** está en el [README de `email`](../../src/main/java/com/gresk/modules/email/README.md#qué-se-manda-a-anthropic).

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `GMAIL_NOT_CONNECTED` | 409 | No hay Gmail conectado |
| `GMAIL_LABEL_NOT_FOUND` | 400 | La etiqueta elegida ya no está en Gmail |
| `INVALID_OAUTH_STATE` | 400 | El permiso ha caducado o no es suyo |
| `INVALID_DRAFT_REPLY_STATUS` | 409 | El borrador ya se envió o se descartó |
| `EMAIL_SEND_FAILED` | 502 | Gmail no ha aceptado el correo |
| `INVALID_EMAIL_STATE` | 409 | El correo no se puede volver a clasificar ahora |
| `ATTACHMENT_REJECTED` | 422 | El fichero está bloqueado o no se admite |
| `AI_LIMIT_REACHED` | 429 | Se ha gastado el cupo de IA del día |
| `AI_UNAVAILABLE` | 502 | La IA no responde |
| `EMAIL_MESSAGE_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- Si la promotora borra la etiqueta en Gmail, dejan de entrar correos; los ajustes se lo dicen al abrirlos.
- Si Gmail tarda más de 20 segundos en contestar a un envío, no se sabe si salió: al aprobarlo otra vez puede llegar repetido.
