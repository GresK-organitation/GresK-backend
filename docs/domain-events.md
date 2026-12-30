# Eventos de dominio

Qué eventos publica cada módulo, quién los escucha y qué pasa si el que escucha falla. Las normas están en
[`engineering/conventions.md`](engineering/conventions.md). `DomainEventsTest` comprueba que están todos y que todos siguen el mismo estilo.

- **Estilo estándar:** record inmutable en `<modulo>.api.event`, publicado desde un caso de uso y escuchado con
  `@TransactionalEventListener(phase = AFTER_COMMIT)` y `@Async`. En la tabla, «asíncrono».
- **Única excepción:** los dos eventos de registro, que van en la misma transacción. El motivo está [más abajo](#userregisteredevent-y-promoterregisteredevent).
- Un evento sin quien lo escuche no cuesta nada: ni se guarda ni se procesa.

| Evento | Lo publica | Cuándo | Datos | Lo escucha | Cómo | Repetirlo |
|---|---|---|---|---|---|---|
| `UserRegisteredEvent` | `account` | Se crea la cuenta de un fan | `accountId`, `email`, `name`, `description`, `city`, `musicGenres`, `avatarAssetId` | `user`: crea su perfil | **Síncrono, en la misma transacción** | `users.account_id` es único |
| `PromoterRegisteredEvent` | `account` | Se crea la cuenta de una promotora | `accountId`, `email`, `companyName`, `description`, `street`, `city`, `country`, `musicalGenres`, `logoAssetId`, `phone`, `website` | `promoter`: crea su perfil | **Síncrono, en la misma transacción** | `promoters.account_id` es único |
| `TicketPurchasedEvent` | `ticket` | El pago ha ido bien y la entrada pasa a `PURCHASED` | `ticketId`, `userId`, `eventId`, `referralRecommendationId` | `tastemaker`: atribuye la venta a la recomendación que la trajo | Asíncrono | `recommendation_attributions.ticket_id` es único |
| `EventCancelledEvent` | `event` | Se cancela un concierto, al cancelar su producción | `eventId`, `promoterId` | `ticket`: cancela sus entradas y marca las pagadas por devolver | Asíncrono | Las ya canceladas no se tocan |
| `TicketUsedEvent` | `ticket` | La entrada se escanea en la puerta y pasa a `USED` | `ticketId`, `userId`, `eventId` | `passport`: emite el sello, recalcula el nivel y concede insignias | Asíncrono | `passport_stamps.ticket_id` es único |
| `ReviewSubmittedEvent` | `review` | Alguien publica una reseña, verificada o no | `userId` | `musicdna`: calcula su ADN musical si no lo tiene o si tiene más de 30 días | Asíncrono | El segundo ve que ya está al día |
| `JournalEntryCreatedEvent` | `journal` | Alguien añade una entrada a su diario | `userId` | `musicdna`: igual que con una reseña | Asíncrono | El segundo ve que ya está al día |
| `ContractSignedEvent` | `contract` | Un contrato queda firmado, a mano o al subir su PDF firmado | `contractId`, `promoterId`, `type`, `eventId`, `referenceNumber`, `counterparty`, `fee`, `currency` | `contract`: lo apunta en la agenda si es de actuación y tiene evento | Asíncrono | La tarea lleva el id del contrato: no se duplica |
| `EmailReceivedEvent` | `email` | Hay un correo recibido por clasificar | `emailId` | `email`: lo clasifica | Asíncrono | El correo se reserva antes de clasificarlo |
| `ThreadActivityEvent` | `email` | Se clasifica un correo recibido o se guarda uno enviado | `promoterId`, `threadId` | `email`: resume la negociación | Asíncrono | Si el resumen ya incluye el último mensaje, no hace nada |
| `UserFollowedEvent` | `social` | Alguien empieza a seguir a otra persona, directamente o al aceptarle la solicitud | `followerId`, `followeeId` | Nadie todavía | — | — |
| `FollowRequestedEvent` | `social` | Alguien pide seguir una cuenta privada | `requesterId`, `targetId` | Nadie todavía | — | — |
| `StampEarnedEvent` | `passport` | Una entrada escaneada da un sello | `stampId`, `userId`, `eventId` | Nadie todavía | — | — |
| `SetlistConfirmedEvent` | `setlist` | La promotora cierra el setlist de su concierto | `setlistId`, `eventId`, `songCount` | Nadie todavía | — | — |
| `DemandSignalRaisedEvent` | `discovery` | Alguien pide que un artista venga a su ciudad | `artistId`, `userId`, ciudad (`citySlug`, `cityName`, `countryCode`, `latitude`, `longitude`), `activeVotesInCity`, `activeVotes`, `source`, `occurredAt` | Nadie todavía | — | — |
| `DemandSignalWithdrawnEvent` | `discovery` | Alguien retira ese voto | `artistId`, `userId`, `citySlug`, `activeVotesInCity`, `occurredAt` | Nadie todavía | — | — |
| `CityDemandThresholdReachedEvent` | `discovery` | Una ciudad llega a 25, 50, 100 o 250 votos por un artista; una vez por umbral | `artistId`, ciudad (los mismos datos), `threshold`, `activeVotes`, `occurredAt` | Nadie todavía: el panel lee los umbrales guardados | — | — |

## Si falla quien escucha

**Los asíncronos se reintentan.** Spring Modulith guarda cada entrega en `event_publication`, en la misma transacción que publica el evento, y
la borra cuando quien escucha termina bien. Si falla, o si la aplicación se para a medias, la fila se queda y el job `event-retry-incomplete`
([`scheduled-jobs.md`](scheduled-jobs.md)) lo vuelve a entregar cada hora, a partir de los 10 minutos y durante dos días. La decisión está en
[`ADR-007`](adr/ADR-007-registro-de-eventos.md).

- **Quien publica no se entera:** la compra, el escaneo o la firma ya están guardados y no se deshacen. El error queda en el log.
- **Quien escucha tiene que ser idempotente:** puede recibir el mismo evento dos veces.
- **Pasados dos días** la fila se queda, y el job avisa en el log cada vez. Para mirarlas:

  ```sql
  SELECT publication_date, listener_id, serialized_event FROM event_publication ORDER BY publication_date;
  ```

  Arreglada la causa, `UPDATE event_publication SET publication_date = now() - interval '1 hour' WHERE id = '…'` hace que el job lo intente otra vez.
- **Los dos de `email` no usan esos reintentos:** capturan sus errores, así que para el registro siempre terminan bien. Un correo sin clasificar lo
  recoge `email-recover-pending`; un resumen fallido se pone al día con el siguiente mensaje. Repetirlos costaría llamadas a la IA.
- **Los síncronos no se guardan:** si fallan, se deshace todo y quien se registra recibe el error.

Si cambias el nombre, el paquete o los campos de un evento, los que estén a medias en ese momento no se podrán leer. Comprueba antes del despliegue
que `event_publication` está vacía.

## `UserRegisteredEvent` y `PromoterRegisteredEvent`

El id de la cuenta, su email, los datos del perfil y el id de la imagen, ya subida.

- **Por qué son síncronos**, a diferencia de la norma: una cuenta sin perfil no sirve. Quien se registra entraría y cada
  pantalla respondería 404, sin forma de volver a crearlo. Con `@EventListener`, si el perfil falla se deshace también la
  cuenta, quien se registra recibe el error y puede volver a intentarlo con el mismo email.
- **La imagen** se sube a Cloudinary antes de abrir la transacción, para no retener una conexión mientras tanto. Si la
  transacción falla, se borra.
- **Idempotencia:** `users.account_id` y `promoters.account_id` son únicos.

## `TicketPurchasedEvent`

`ticketId`, `userId`, `eventId`, `referralRecommendationId` (null si la compra no viene de una recomendación).

- Una reserva sin pagar o un pago fallido no lo publican.
- **Idempotencia:** `recommendation_attributions.ticket_id` es único. Un evento repetido no duplica la atribución.

## `TicketUsedEvent`

`ticketId`, `userId`, `eventId`.

- **Idempotencia:** `passport_stamps.ticket_id` es único y el sello se inserta con `ON CONFLICT DO NOTHING`. Si ya existía, no se
  recalcula el nivel ni se publica `StampEarnedEvent`.

## `EventCancelledEvent`

`eventId`, `promoterId`.

- La venta se cierra antes, en la transacción que cancela el concierto: mientras llega el aviso no se vende ninguna más.
- **Idempotencia:** solo se tocan las entradas que no están canceladas, con la fila bloqueada.

## `ReviewSubmittedEvent` y `JournalEntryCreatedEvent`

`userId`.

- **Idempotencia:** los avisos de una misma persona van en fila y el segundo ve que el ADN ya está al día.

## `ContractSignedEvent`

`contractId`, `promoterId`, `type`, `eventId`, `referenceNumber`, `counterparty`, `fee` y `currency`. Todo desde `eventId`, menos el
número, puede ser null.

- **Si la agenda falla**, el contrato sigue firmado y la tarea se añade en un reintento.
- **Idempotencia:** la tarea se crea con el id del contrato (`NewTask.id`). Si ya existe, no se hace nada.

## `EmailReceivedEvent`

`emailId`.

- **Idempotencia:** el correo se reserva antes de clasificarlo. Con el evento repetido, el segundo no hace nada.
- **Se recupera solo:** si se pierde, `email-recover-pending` lo vuelve a publicar.

## `ThreadActivityEvent`

`promoterId` y `threadId`, el identificador de Gmail.

- **Idempotencia:** los de un mismo hilo van en fila, y si el resumen ya incluye el último mensaje no se llama a la IA.
- **Si se pierde**, el resumen se pone al día con el siguiente mensaje o cuando lo pide la promotora.
