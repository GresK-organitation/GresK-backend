# Módulo ticket

Responsabilidad: vender entradas y validarlas en la puerta sin vender de más ni dejar pasar dos veces la misma.

## Funcionalidades

Para el fan:

- Comprar una entrada por concierto.
- Ver sus entradas, en cualquier estado, y el QR de las pagadas.

Para la promotora:

- Escanear entradas en la puerta de sus conciertos.
- Seguir la entrada de público en directo: vendidas, escaneadas y ritmo por cuartos de hora.
- Ver sus ventas por día y por precio.

## Modelo de dominio

- **`Ticket`** (agregado): de quién es, para qué evento, cuánto se pagó, su estado y su `QrCode`, que lleva el id de la entrada.
- `TicketRevenue`: la recaudación, con lo que se pagó por cada entrada. El precio del evento solo cubre las importadas sin precio.
- `TicketSales`: los totales vendidos de un evento.

```mermaid
stateDiagram-v2
    [*] --> PENDING_PAYMENT: reservar plaza
    PENDING_PAYMENT --> PURCHASED: pago correcto
    PENDING_PAYMENT --> CANCELLED: pago fallido o 15 minutos sin pagar
    PURCHASED --> USED: escaneo en la puerta
    PURCHASED --> CANCELLED: concierto cancelado
    USED --> CANCELLED: concierto cancelado
```

En todo el módulo, *vendida* significa `PURCHASED` o `USED`.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `PurchaseTicketUseCase` | Persona con sesión | Reserva la plaza, cobra y confirma | `TicketPurchasedEvent` |
| `GetUserTicketsUseCase` | Persona con sesión | Sus entradas | — |
| `GetTicketQrUseCase` | Dueño de la entrada | El QR en PNG | — |
| `ScanTicketUseCase` | Promotora del evento | Da la entrada por usada | `TicketUsedEvent` |
| `GetEventAccessStatsUseCase` | Promotora del evento | Entrada de público en directo | — |
| `GetEventSalesTimelineUseCase` | Promotora del evento | Ventas por día y por precio | — |
| `CancelEventTicketsUseCase` | Sistema | Cancela las de un concierto cancelado y marca las pagadas por devolver | — |
| `ExpirePendingTicketsUseCase` | Job | Cancela reservas sin pagar y libera su plaza | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/tickets` | Con sesión | Comprar |
| GET | `/api/v1/users/me/tickets` | Con sesión | Mis entradas, paginadas |
| GET | `/api/v1/tickets/{id}/qr` | Con sesión | El QR en PNG |
| POST | `/api/v1/tickets/{id}/scan` | PROMOTER | Validar en la puerta |
| GET | `/api/v1/events/{eventId}/access-stats` | PROMOTER | Acceso en directo |
| GET | `/api/v1/events/{eventId}/sales-timeline` | PROMOTER | Ventas |

Una entrada o un evento ajenos responden 404, igual que si no existieran.

## Integración con otros módulos

- Ofrece `TicketApi`: una entrada vendida y las de una persona (`review`), quién entró de verdad (`musicdna`) y lo vendido por
  evento, con cuántas se han usado (`finance`, `expense` y `overview`).
- Usa `EventTicketingApi` para ocupar y liberar plazas y para saber si es la hora de entrar, y `EventApi` para las estadísticas de la promotora.
- Publica `TicketPurchasedEvent` (lo escucha `tastemaker`) y `TicketUsedEvent` (lo escucha `passport`): ver
  [`docs/domain-events.md`](../../../../../../../docs/domain-events.md). Escucha `EventCancelledEvent` (`event`).
- Declara `EarlyAccessProvider`, que implementa `passport`: mientras un concierto está en venta anticipada solo compra quien la ha canjeado.
- Cuenta las entradas vendidas y validadas ([métricas](../../../../../../../docs/observability.md#métricas)).

## Persistencia

`tickets` (V4 y V13). `refund_due_at` dice desde cuándo hay que devolver una entrada: `SELECT * FROM tickets WHERE refund_due_at IS NOT NULL`. Un índice único parcial impide dos entradas sin cancelar de la misma persona para el mismo evento.

- La compra son dos transacciones cortas, reservar y confirmar, con el cobro en medio y sin conexión abierta.
- Todo cambio de estado bloquea antes la fila (`findByIdForUpdate`), y `version` detecta lo que se escape.
- Los totales de ventas se suman en la base de datos, con una consulta para todos los eventos que se pidan.

## Adaptadores externos

- **Pasarela de pago** (`PaymentGateway`): hoy es simulada y siempre acepta. La respuesta de la compra lo dice en `paymentMode`, y
  en producción la aplicación no arranca con ella salvo que se permita a propósito.
- **QR**: se dibuja con ZXing, sin salir del servidor.

## Jobs programados

| Job | Cuándo | Qué hace |
|---|---|---|
| `expire-pending-tickets` | Cada minuto | Cancela las entradas con más de 15 minutos sin pagar y libera su plaza |

## Tests

- Dominio: `TicketTest`.
- Casos de uso y `api` con los puertos en memoria: `PurchaseTicketServiceTest`, `TicketServicesTest`,
  `GetEventAccessStatsServiceTest`, `GetEventSalesTimelineServiceTest`.
- Web: `TicketControllerTest`.
- Integración con PostgreSQL, con 50 compras a la vez: `TicketPurchaseAndScanIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.ticket.**'
```

## Decisiones y limitaciones conocidas

- **Se escanea desde 6 horas antes hasta 8 después** de empezar el concierto (lo decide `event`). Si está usada o cancelada, se dice eso antes.
- **Si el cobro sale bien y falla la confirmación, no hay reembolso automático**: queda en el log. Está decidido que se devuelva solo, y se
  programa al conectar una pasarela real.
- **Devolver el dinero de un concierto cancelado** también espera a la pasarela real: hoy la entrada solo queda marcada.
