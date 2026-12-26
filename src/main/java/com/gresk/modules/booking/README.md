# Módulo booking

Responsabilidad: las fechas que una promotora reserva para sus artistas, desde la primera opción hasta que se confirman o se caen.

## Funcionalidades

Para la promotora:

- Reservar una fecha como primera o segunda opción, con caducidad.
- Saber si choca con la exclusividad territorial de otra fecha del mismo artista, y reservar igualmente si quiere.
- Pasarla a segunda opción, confirmarla, cambiarla de día o cancelarla.
- Seguir sus hitos (pagos, licencias, riders...), que se mueven con la fecha.
- Preparar la hoja de ruta del día.
- Ver las fechas por sala (gantt) y por artista.

## Modelo de dominio

- **`Booking`** (agregado): artista, recinto, fecha, estado, hitos, exclusividad y hoja de ruta.
  - `VenueRef`: el recinto tal como se escribió. Puede no estar en el catálogo.
  - `Milestone`: algo que hacer a unos días del concierto. Lo completado ya no se mueve de fecha.
  - `TerritorialExclusivity` y `Territory`: dónde y cuántos días no puede tocar cerca. Se compara por ciudad o, si hay radio, por
    región.
  - `DaySheet`: la hoja de ruta, por hora del recinto.

```mermaid
stateDiagram-v2
    [*] --> HOLD_1
    [*] --> HOLD_2
    HOLD_1 --> HOLD_2
    HOLD_1 --> CONFIRMED
    HOLD_2 --> CONFIRMED
    HOLD_1 --> EXPIRED
    HOLD_2 --> EXPIRED
    HOLD_1 --> CANCELLED
    HOLD_2 --> CANCELLED
    CONFIRMED --> CANCELLED
```

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateHoldUseCase` | Promotora | Reserva una fecha como opción | — |
| `CheckExclusivityUseCase` | Promotora | Dice con qué fechas chocaría | — |
| `ListBookingsUseCase`, `GetBookingUseCase` | Promotora | Sus reservas | — |
| `PromoteHoldUseCase` | Promotora | Pasa a segunda opción o confirma | — |
| `RescheduleBookingUseCase` | Promotora | Cambia la fecha, los hitos pendientes y la hoja de ruta | — |
| `CancelBookingUseCase` | Promotora | Cancela y apunta el motivo | — |
| `CompleteMilestoneUseCase`, `SkipMilestoneUseCase` | Promotora | Cierra un hito | — |
| `UpdateDaySheetUseCase` | Promotora | Sustituye la hoja de ruta | — |
| `GetVenueGanttUseCase`, `GetArtistTimelineUseCase` | Promotora | Fechas por sala y por artista | — |
| `ExpireBookingHoldsUseCase` | Job | Caduca las opciones vencidas | — |

## API REST

Todas las rutas son para el rol `PROMOTER`. Una reserva de otra promotora responde 404 `BOOKING_NOT_FOUND`.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/bookings/holds` | Reservar una fecha |
| GET | `/api/v1/bookings?from=&to=&status=&page=&size=` | Listado paginado, por fecha del concierto |
| GET | `/api/v1/bookings/{id}` | Una reserva |
| PATCH | `/api/v1/bookings/{id}/{promote, reschedule}` | Subir de opción o confirmar; cambiar de fecha |
| POST | `/api/v1/bookings/{id}/cancel` | Cancelar |
| PATCH | `/api/v1/bookings/{id}/milestones/{milestoneId}/{complete, skip}` | Cerrar un hito |
| GET, PUT | `/api/v1/bookings/{id}/day-sheet` | Hoja de ruta |
| POST | `/api/v1/bookings/exclusivity/check` | Ver con qué fechas chocaría |
| GET | `/api/v1/bookings/venues/gantt?from=&to=&venueId=` | Fechas por sala |
| GET | `/api/v1/bookings/artists/{artistId}/timeline?from=&to=` | Fechas de un artista |

El gantt y la gira de un artista no van por páginas: se dibujan enteros y los acota el rango, de cuatro años como mucho.

## Integración con otros módulos

- **Ofrece** `BookingApi`: varias reservas de una promotora con su hoja de ruta. La usa `logistics` para el libro de gira.
- **Usa** `ArtistApi`: comprobar que el artista es de la promotora y poner su nombre.
- `artist` lee la tabla `bookings` para el resumen de su ficha.
- No publica ni escucha eventos.

## Persistencia

`bookings`, `booking_milestones` y `booking_day_sheet_entries` (V7). `bookings` tiene `version`, que protege también a sus
hitos y a su hoja de ruta porque solo cambian a través de ella. Índices por promotora y fecha, por artista y promotora, por sala y,
solo para las opciones, por caducidad.

## Adaptadores externos

No tiene.

## Jobs programados

`BookingHoldScheduler`, cada minuto: caduca las opciones vencidas. Cada una va en su transacción y se vuelve a leer antes de
cambiarla, así que repetirlo no cambia nada.

## Tests

- Dominio y casos de uso con los puertos en memoria: `BookingTest`, `BookingValueObjectsTest`, `BookingServicesTest`.
- Web: `BookingControllersTest`.
- Integración con PostgreSQL: `BookingLifecycleIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.booking.**'
```

## Decisiones y limitaciones conocidas

- **La exclusividad no mide distancias**: un recinto fuera del catálogo no tiene coordenadas.
- **Cambiar la fecha no comprueba la exclusividad en el servidor**: el panel llama antes a `/exclusivity/check` y avisa, sin bloquear.
- **Confirmar no crea la producción**: la crea la promotora desde la reserva. `linkedEventId` y `linkedContractId` existen en la
  tabla, pero nada los rellena todavía.
- **La opción es interna**: no avisa a la sala ni impide que otra promotora pida la misma fecha.
- **La hoja de ruta usa el día de Madrid** al cambiar la fecha del concierto.
