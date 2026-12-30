# Compra de entrada y pago

Una entrada por persona y concierto. Se reserva la plaza, se cobra y se emite el QR, en ese orden. **El pago es simulado**: la única pasarela que hay acepta
siempre y no cobra nada.

```mermaid
sequenceDiagram
    actor F as Fan
    participant T as ticket
    participant E as event
    participant PG as PaymentGateway
    participant DB as PostgreSQL
    participant TM as tastemaker
    F->>T: POST /tickets
    rect rgba(128, 128, 128, 0.15)
        Note over T,DB: Transacción 1: reservar
        T->>E: EventTicketingApi.reserveSeat
        E->>DB: resta una plaza si queda (UPDATE atómico)
        T->>DB: entrada en PENDING_PAYMENT
    end
    T->>PG: charge, fuera de toda transacción
    alt pago correcto
        rect rgba(128, 128, 128, 0.15)
            Note over T,DB: Transacción 2: confirmar
            T->>DB: entrada en PURCHASED con su QR
        end
        T-->>F: 201 con paymentMode SIMULATED
        T--)TM: TicketPurchasedEvent
    else pago rechazado
        T->>DB: entrada en CANCELLED y plaza libre
        T-->>F: 402 PAYMENT_FAILED
    end
```

## Módulos

- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): la entrada, el cobro y el QR.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): las plazas y si está a la venta.
- [`tastemaker`](../../src/main/java/com/gresk/modules/tastemaker/README.md): apunta la venta a la recomendación que la trajo.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /tickets` | Con sesión | Comprar una entrada |
| `GET /users/me/tickets` | Con sesión | Mis entradas |
| `GET /tickets/{id}/qr` | Con sesión | El QR de mi entrada, en PNG |
| `GET /events/{eventId}/sales-timeline` | Promotora | Ventas de mi evento, por día y por precio |

## Reglas

- **No se vende de más:** la plaza se resta con una sola sentencia que solo funciona si queda alguna.
- **No se cobra dentro de una transacción**, para no retener una conexión mientras responde la pasarela.
- **Una entrada por persona y concierto.** Lo garantiza la restricción `uq_tickets_user_event`, también con dos compras a la vez.
- **Reserva sin pagar:** a los 15 minutos un job la cancela y libera la plaza.
- **Venta anticipada:** mientras el concierto tenga activo el acceso anticipado, solo compra quien lo ha canjeado ([pasaporte](pasaporte-e-insignias.md)).
- **Concierto cancelado:** sus entradas se cancelan y las pagadas quedan marcadas por devolver (`refundPending`).
- **Producción:** con la pasarela simulada, el perfil `prod` no arranca salvo que se ponga `GRESK_PAYMENTS_ALLOW_FAKE=true`.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `TICKET_ALREADY_PURCHASED` | 409 | Ya tiene entrada para ese concierto |
| `TICKETS_SOLD_OUT` | 409 | No quedan plazas |
| `EARLY_ACCESS_REQUIRED` | 403 | Está en venta anticipada y no la ha canjeado |
| `EVENT_NOT_ON_SALE` | 409 | No está publicado, está cancelado o ha terminado |
| `EVENT_ALREADY_STARTED` | 409 | El concierto ya ha empezado |
| `EVENT_NOT_FOUND` | 404 | El concierto no existe |
| `PAYMENT_FAILED` | 402 | La pasarela rechaza el cobro |
| `TICKET_NOT_FOUND` | 404 | Se pide el QR de una entrada que no existe o es de otra persona |

## Limitaciones conocidas

- **Si el cobro sale bien y falla la confirmación, no hay reembolso automático**: queda en el log. Decidido: se devolverá solo, y se programa al conectar la pasarela real.
- Las entradas de un concierto cancelado quedan por devolver, pero el dinero lo devolverá la pasarela real. Tampoco hay transferencia de entradas.
