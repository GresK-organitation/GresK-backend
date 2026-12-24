# Eventos de dominio

Qué eventos publica cada módulo, quién los escucha y qué pasa si el que escucha falla. Las normas están en
[`engineering/conventions.md`](engineering/conventions.md). Por ahora recoge los de `account`, `ticket`, `review`, `setlist`,
`discovery`, `journal`, `social`, `passport`, `contract` y `email`; los demás se añaden al refactorizar cada módulo.

| Evento | Lo publica | Cuándo | Lo escucha | Cómo |
|---|---|---|---|---|
| `account.api.event.UserRegisteredEvent` | `account`, `RegisterUserAccountService` | Se crea la cuenta de un fan | `user`, `UserModuleEventListener`: crea su perfil | **Síncrono, en la misma transacción** |
| `account.api.event.PromoterRegisteredEvent` | `account`, `RegisterPromoterAccountService` | Se crea la cuenta de una promotora | `promoter`, `PromoterModuleEventListener`: crea su perfil | **Síncrono, en la misma transacción** |
| `ticket.api.event.TicketPurchasedEvent` | `ticket`, `TicketReservationService.confirm` | El pago ha ido bien y la entrada pasa a `PURCHASED` | `tastemaker`, `TastemakerModuleEventListener`: atribuye la venta a la recomendación que la trajo | Asíncrono, después del commit |
| `ticket.api.event.TicketUsedEvent` | `ticket`, `ScanTicketService` | La entrada se escanea en la puerta y pasa a `USED` | `passport`, `PassportModuleEventListener`: emite el sello, recalcula el nivel y concede insignias | Asíncrono, después del commit |
| `review.api.event.ReviewSubmittedEvent` | `review`, `SubmitReviewService` | Alguien publica una reseña, verificada o no | `musicdna`, `MusicDnaEventListener`: calcula su ADN musical si no lo tiene o si tiene más de 30 días | Asíncrono, después del commit |
| `journal.api.event.JournalEntryCreatedEvent` | `journal`, `CreateJournalEntryService` | Alguien añade una entrada a su diario | `musicdna`, `MusicDnaEventListener`: igual que con una reseña | Asíncrono, después del commit |
| `social.api.event.UserFollowedEvent` | `social`, `RequestFollowService` y `AnswerFollowRequestService` | Alguien empieza a seguir a otra persona, directamente o al aceptarle la solicitud | Nadie todavía | — |
| `social.api.event.FollowRequestedEvent` | `social`, `RequestFollowService` | Alguien pide seguir una cuenta privada | Nadie todavía | — |
| `passport.api.event.StampEarnedEvent` | `passport`, `RegisterCheckInService` | Una entrada escaneada da un sello | Nadie todavía | — |
| `setlist.api.event.SetlistConfirmedEvent` | `setlist`, `ConfirmSetlistService` | La promotora cierra el setlist de su concierto | Nadie todavía | — |
| `discovery.api.event.DemandSignalRaisedEvent` | `discovery`, `RaiseDemandSignalService` | Alguien pide que un artista venga a su ciudad | Nadie todavía | — |
| `discovery.api.event.DemandSignalWithdrawnEvent` | `discovery`, `WithdrawDemandSignalService` | Alguien retira ese voto | Nadie todavía | — |
| `discovery.api.event.CityDemandThresholdReachedEvent` | `discovery`, `RaiseDemandSignalService` | Una ciudad llega a 25, 50, 100 o 250 votos por un artista; una vez por umbral | Nadie todavía | — |
| `contract.api.event.ContractSignedEvent` | `contract`, `SignContractService` | Un contrato queda firmado, a mano o al subir su PDF firmado | `contract`, `ContractModuleEventListener`: lo apunta en la agenda si es de actuación y tiene evento | Asíncrono, después del commit |
| `email.api.event.EmailReceivedEvent` | `email`, `IngestEmailService`, `ReprocessEmailService` y `RecoverPendingWorkService` | Hay un correo recibido por clasificar | `email`, `EmailReceivedEventListener`: lo clasifica | Asíncrono, después del commit |
| `email.api.event.ThreadActivityEvent` | `email`, al clasificar un correo recibido y al guardar uno enviado | Una conversación tiene un mensaje nuevo | `email`, `ThreadActivityEventListener`: resume la negociación | Asíncrono, después del commit |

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

## `ReviewSubmittedEvent` y `JournalEntryCreatedEvent`

`userId`.

- **Idempotencia:** los avisos de una misma persona van en fila y el segundo ve que el ADN ya está al día.

## `SetlistConfirmedEvent`

`setlistId`, `eventId`, `songCount`.

## `ContractSignedEvent`

`contractId`, `promoterId`, `type`, `eventId`, `referenceNumber`, `counterparty`, `fee` y `currency`. Todo desde `eventId`, menos el
número, puede ser null.

- **Si la agenda falla**, el contrato sigue firmado y falta la tarea.
- **Idempotencia:** un contrato solo se firma una vez, así que el evento sale una vez. No se reintenta.

## `EmailReceivedEvent`

`emailId`.

- **Idempotencia:** el correo se reserva antes de clasificarlo. Con el evento repetido, el segundo no hace nada.
- **Se recupera solo:** si se pierde, `email-recover-pending` lo vuelve a publicar.

## `ThreadActivityEvent`

`promoterId` y `threadId`, el identificador de Gmail.

- **Idempotencia:** los de un mismo hilo van en fila, y si el resumen ya incluye el último mensaje no se llama a la IA.
- **Si se pierde**, el resumen se pone al día con el siguiente mensaje o cuando lo pide la promotora.

## Si falla quien escucha

Los de `ticket`, `review` y `journal` usan `@TransactionalEventListener(phase = AFTER_COMMIT)` y `@Async`: la compra, el escaneo o la
reseña ya están guardados, así que un fallo en quien escucha no los deshace. El error queda en el log.

**No hay reintentos**, salvo en `EmailReceivedEvent`. Si el proceso se cae entre el commit y el listener, o el listener falla, ese sello o esa atribución
se pierde. Los listeners son idempotentes, así que se puede volver a lanzar el evento sin duplicar nada.
