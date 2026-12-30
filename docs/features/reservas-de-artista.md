# Reservas de artista

La fecha de un artista, desde la primera opción hasta que se confirma o se cae. Es distinta de la opción de recinto, que vive en la [producción](produccion-y-holds.md).

```mermaid
sequenceDiagram
    actor P as Promotora
    participant B as booking
    participant A as artist
    participant J as BookingHoldScheduler
    P->>B: POST /bookings/exclusivity/check
    B-->>P: fechas del artista que chocan
    P->>B: POST /bookings/holds
    B->>A: ArtistApi (¿es suyo?)
    alt choca con la exclusividad y no se fuerza
        B-->>P: 409 TERRITORIAL_EXCLUSIVITY_CONFLICT
    else libre o forzada
        B-->>P: 201 en HOLD_1 o HOLD_2, con sus hitos
    end
    opt caduca
        J->>B: cada minuto
        B->>B: EXPIRED
    end
    P->>B: PATCH /bookings/{bookingId}/promote
    B-->>P: CONFIRMED
    P->>B: PATCH /bookings/{bookingId}/reschedule
    B->>B: mueve los hitos y la hoja de ruta
```

## Módulos

- [`booking`](../../src/main/java/com/gresk/modules/booking/README.md): la reserva, sus hitos y su hoja de ruta.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): de quién es el artista.
- [`logistics`](../../src/main/java/com/gresk/modules/logistics/README.md): usa la hoja de ruta en el libro de gira.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /bookings/exclusivity/check` | Promotora | Ver si una fecha choca con otras del artista |
| `POST /bookings/holds` | Promotora | Reservar una fecha |
| `GET /bookings` | Promotora | Mis reservas entre dos fechas |
| `GET /bookings/{bookingId}` | Promotora | Una reserva |
| `PATCH /bookings/{bookingId}/promote` | Promotora | Pasar a segunda opción o confirmar |
| `PATCH /bookings/{bookingId}/reschedule` | Promotora | Cambiar de fecha |
| `POST /bookings/{bookingId}/cancel` | Promotora | Cancelar |
| `PATCH /bookings/{bookingId}/milestones/{milestoneId}/complete` | Promotora | Completar un hito |
| `PATCH /bookings/{bookingId}/milestones/{milestoneId}/skip` | Promotora | Omitir un hito |
| `GET /bookings/{bookingId}/day-sheet` | Promotora | La hoja de ruta del día |
| `PUT /bookings/{bookingId}/day-sheet` | Promotora | Guardar la hoja de ruta |
| `GET /bookings/venues/gantt` | Promotora | Las fechas reservadas de cada sala |
| `GET /bookings/artists/{artistId}/timeline` | Promotora | Las fechas de un artista |

## Reglas

- **Estados:** `HOLD_1` o `HOLD_2` → `CONFIRMED`, `CANCELLED` o `EXPIRED`. Una confirmada solo se puede cancelar.
- **Exclusividad territorial:** el artista no toca en una zona desde unos días antes hasta unos días después. Se compara por ciudad o, si hay radio, por región. Se puede reservar igualmente con `forceIgnoreConflicts`.
- **Los hitos** (pagos, licencias, riders…) se cuentan en días respecto al concierto y se mueven con él. Los completados no.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `TERRITORIAL_EXCLUSIVITY_CONFLICT` | 409 | Choca con otra fecha del artista |
| `HOLD_EXPIRATION_REQUIRED` | 422 | Falta la caducidad de la opción |
| `INVALID_BOOKING_STATUS_TRANSITION` | 422 | El estado no permite la operación |
| `MILESTONE_ALREADY_COMPLETED` | 422 | El hito ya está hecho |
| `DAY_SHEET_NOT_FOUND` | 404 | Aún no hay hoja de ruta |
| `BOOKING_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- Confirmar una reserva no crea la producción: la crea la promotora desde ella.
- Cambiar la fecha no comprueba la exclusividad en el servidor: el panel la consulta antes y avisa, sin bloquear.
