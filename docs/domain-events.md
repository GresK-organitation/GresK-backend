# Eventos de dominio

Qué eventos publica cada módulo, quién los escucha y qué pasa si el que escucha falla. Las normas están en
[`engineering/conventions.md`](engineering/conventions.md). Por ahora recoge los de `account` y `ticket`; los
demás se añaden al refactorizar cada módulo.

| Evento | Lo publica | Cuándo | Lo escucha | Cómo |
|---|---|---|---|---|
| `account.api.event.UserRegisteredEvent` | `account`, `RegisterUserAccountService` | Se crea la cuenta de un fan | `user`, `UserModuleEventListener`: crea su perfil | **Síncrono, en la misma transacción** |
| `account.api.event.PromoterRegisteredEvent` | `account`, `RegisterPromoterAccountService` | Se crea la cuenta de una promotora | `promoter`, `PromoterModuleEventListener`: crea su perfil | **Síncrono, en la misma transacción** |
| `ticket.api.event.TicketPurchasedEvent` | `ticket`, `TicketReservationService.confirm` | El pago ha ido bien y la entrada pasa a `PURCHASED` | `tastemaker`, `TastemakerModuleEventListener`: atribuye la venta a la recomendación que la trajo | Asíncrono, después del commit |
| `ticket.api.event.TicketUsedEvent` | `ticket`, `ScanTicketUseCase` | La entrada se escanea en la puerta y pasa a `USED` | `passport`, `PassportModuleEventListener`: emite el sello, recalcula el nivel y concede insignias | Asíncrono, después del commit |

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

- **Idempotencia:** si la entrada ya tiene sello no se hace nada, y `passport_stamps.ticket_id` es único.

## Si falla quien escucha

Los de `ticket` usan `@TransactionalEventListener(phase = AFTER_COMMIT)` y `@Async`: la compra o el escaneo ya están guardados,
así que un fallo en pasaporte o en tastemaker no los deshace. El error queda en el log con el id de la entrada.

**No hay reintentos.** Si el proceso se cae entre el commit y el listener, o el listener falla, ese sello o esa atribución
se pierde. Los listeners son idempotentes, así que se puede volver a lanzar el evento sin duplicar nada.
