# Módulo event

Responsabilidad: la ficha de cada concierto (qué, cuándo, dónde, a qué precio y con cuántas plazas) y las reglas para venderlo.

## Funcionalidades

Para el fan:

- Buscar conciertos publicados por género, ciudad, fecha, precio, artista o texto libre, y ver su ficha.
- Ver los que empiezan en las próximas 48 horas y aún tienen plazas.

Para la promotora:

- Preparar una ficha en borrador, publicarla y corregirla con la venta abierta.
- Rebajar la entrada, en el acto o a unas horas del concierto, y quitar la rebaja.
- Ver su calendario y la ocupación de cada día de un mes.

## Modelo de dominio

- **`Event`** (agregado): la ficha, el estado y las reglas de venta.
  - `Capacity`: plazas totales y libres. El aforo no puede bajar de las entradas vendidas.
  - `Price`: importe positivo con dos decimales y su moneda.
  - `FlashDeal`: la rebaja, preparada o activa, por precio exacto o por porcentaje.
  - `VenueSnapshot`: copia de la sala al elegirla. Si la sala cambia después, el concierto anunciado no.
  - `EventRatingStats`: medias de las valoraciones verificadas.

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> PUBLISHED: publicar (género, precio, aforo y fecha)
    PUBLISHED --> SOLD_OUT: última plaza vendida
    SOLD_OUT --> PUBLISHED: plaza liberada o aforo ampliado
    PUBLISHED --> FINISHED: 8 horas después de empezar
    SOLD_OUT --> FINISHED
    DRAFT --> CANCELLED
    PUBLISHED --> CANCELLED
    SOLD_OUT --> CANCELLED
    FINISHED --> CANCELLED: al final no se hizo
```

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateEventUseCase` | Promotora aprobada | Crea un borrador, con su portada | — |
| `UpdateEventUseCase` | Promotora propietaria | Cambia los datos que envía | — |
| `PublishEventUseCase` | Promotora propietaria | Abre la venta y suma un concierto a cada artista | — |
| `SetDiscountUseCase`, `RemoveDiscountUseCase` | Promotora propietaria | Pone o quita la rebaja | — |
| `GetEventUseCase` | Cualquiera | La ficha; un borrador, solo su promotora | — |
| `ListEventsUseCase` | Cualquiera | Busca entre los publicados | — |
| `GetLastMinuteEventsUseCase` | Cualquiera | Los de las próximas 48 horas con plazas | — |
| `GetCalendarEventsUseCase`, `GetHeatmapUseCase` | Promotora | Su calendario y su ocupación | — |
| `ChangeTicketVatRateUseCase` | Promotora | Cambia el IVA que lleva dentro la entrada; 10 % de serie | — |
| `CancelEventUseCase` | Promotora, desde su producción | Cancela el concierto | `EventCancelledEvent` |
| `FinishPastEventsUseCase` | Job | Da por terminados los que empezaron hace 8 horas | — |
| `ApplyFlashDealsUseCase` | Job | Activa y termina rebajas | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/events` | PROMOTER | Crear, `multipart` con `data` y `coverImage` |
| PUT | `/api/v1/events/{id}` | PROMOTER | Editar, igual que crear |
| PUT | `/api/v1/events/{id}/ticket-vat` | PROMOTER | El IVA que lleva dentro el precio |
| PUT | `/api/v1/events/{id}/publish` | PROMOTER | Abrir la venta |
| PUT, DELETE | `/api/v1/events/{id}/discount` | PROMOTER | Rebaja |
| GET | `/api/v1/events` | Público | Buscador paginado |
| GET | `/api/v1/events/last-minute` | Público | Última hora, paginada |
| GET | `/api/v1/events/{id}` | Público | Ficha |
| GET | `/api/v1/events/calendar?from=&to=` | PROMOTER | Mis eventos |
| GET | `/api/v1/events/calendar/heatmap?year=&month=` | PROMOTER | Ocupación por día |

Un evento de otra promotora responde 404, igual que si no existiera.

## Integración con otros módulos

Ofrece cinco interfaces, una por necesidad:

- `EventApi`: la vista resumida de un evento y su propietaria. La usan `agenda`, `finance`, `journal`, `musicdna`, `passport`,
  `quotation`, `review`, `rider`, `show`, `tastemaker` y `ticket`.
- `EventCatalogApi`: los conciertos de un artista o de una ciudad, para `artist`, `discovery` y `user`.
- `EventTicketingApi`: ocupar y liberar plazas y saber si ya se puede entrar, para `ticket`.
- `EventRatingApi`: sumar o corregir una valoración, para `review`.
- `EventListingApi`: crear, editar, publicar y cancelar la ficha de una producción, para `show`.

Usa `PromoterApi` (cuenta aprobada), `VenueApi` (datos de la sala) y `ArtistApi` (nombres del cartel y conciertos tocados). 
Publica `EventCancelledEvent`, que escucha `ticket`: ver [`docs/domain-events.md`](../../../../../../../docs/domain-events.md). No escucha
ninguno.

`trends` y la búsqueda por cercanía de `discovery` leen las tablas `events` y `event_genres` con SQL propio: son estadísticas
que no caben en una vista por evento.

## Persistencia

`events`, `event_genres` y `event_artists` (V4). La sala va copiada en columnas `venue_*_snapshot`.

- Las plazas se ocupan con un `UPDATE` condicionado en la base de datos: dos compras de la última plaza no pueden ganar las dos.
- Leer para cambiar siempre bloquea la fila (`findByIdForUpdate`), y `version` detecta lo que se escape.
- Géneros y cartel se cargan por lotes, no uno a uno.

## Adaptadores externos

La portada va al almacén de imágenes común (`ImageStoragePort`), fuera de la transacción. Si no se puede subir, el evento se guarda
sin ella; si lo que falla es guardar el evento, la imagen se borra.

## Jobs programados

| Job | Cuándo | Qué hace |
|---|---|---|
| `event-finish-past` | Cada 10 minutos | Da por terminados los que empezaron hace más de 8 horas |
| `event-apply-flash-deals` | Cada minuto | Activa las rebajas a las que les toca y termina las que han cumplido su duración |

## Tests

- Dominio: `EventTest`, `EventDiscountTest`, `EventTicketSaleTest`.
- Casos de uso y `api` con los puertos en memoria: `EventServicesTest`.
- Web: `EventControllerTest`.
- Integración con PostgreSQL: `EventLifecycleIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.event.**'
```

## Decisiones y limitaciones conocidas

- **Se da por terminado por la hora**, no porque nadie lo confirme. Por eso la promotora aún lo puede cancelar si al final no se hizo.
- **`revealAt` se guarda y se devuelve, pero no oculta nada**: la sala y el cartel se ven desde que se publica.
- **El calendario corta los días en UTC**, no en hora de Madrid: un concierto a las 00:30 cuenta en el día anterior.
- **La búsqueda por artista** mira como mucho los 1000 primeros nombres que coinciden.
