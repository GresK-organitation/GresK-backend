# Publicación de evento

La ficha de venta es lo que ve el público: cartel, precio, aforo y portada. Se prepara en borrador y se publica cuando está completa. Hay dos caminos: desde
una producción, que es el que usa el panel, o creando el evento directamente.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant SH as show
    participant EV as event
    participant IMG as Cloudinary
    participant DB as PostgreSQL
    P->>SH: PUT /shows/{showId}/listing
    SH->>EV: EventListingApi (crear o cambiar la ficha)
    EV->>DB: evento en DRAFT
    SH->>IMG: portada, fuera de la transacción
    P->>SH: POST /shows/{showId}/open-sales
    SH->>SH: Show.openSales (simulación y ficha)
    SH->>EV: EventListingApi (publicar)
    EV->>EV: Event.publish
    alt falta género, precio, aforo o fecha
        EV-->>P: 422 INCOMPLETE_EVENT
    else completa
        EV->>DB: evento en PUBLISHED y producción en EN_VENTA
        EV-->>P: 200
    end
```

## Módulos

- [`event`](../../src/main/java/com/gresk/modules/event/README.md): la ficha, su estado y las reglas de venta.
- [`show`](../../src/main/java/com/gresk/modules/show/README.md): la producción de la que sale la ficha.
- [`venue`](../../src/main/java/com/gresk/modules/venue/README.md): los datos de la sala, que se copian en el evento.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): los nombres del cartel.
- [`promoter`](../../src/main/java/com/gresk/modules/promoter/README.md): comprueba que la cuenta esté aprobada.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `PUT /shows/{showId}/listing` | Promotora | Guardar la ficha de venta |
| `POST /shows/{showId}/open-sales` | Promotora | Abrir la venta |
| `POST /events` | Promotora | Crear un evento |
| `PUT /events/{id}` | Promotora | Editar mi evento |
| `PUT /events/{id}/ticket-vat` | Promotora | Cambiar el IVA de la entrada |
| `PUT /events/{id}/publish` | Promotora | Abrir la venta de mi evento |
| `GET /events` | Cualquiera | Buscar eventos publicados |
| `GET /events/{id}` | Cualquiera | Ficha de un evento |
| `GET /events/last-minute` | Cualquiera | Última hora |
| `PUT /events/{id}/discount` | Promotora | Rebajar la entrada |
| `DELETE /events/{id}/discount` | Promotora | Quitar la rebaja |
| `GET /events/calendar` | Promotora | Mis eventos entre dos días |
| `GET /events/calendar/heatmap` | Promotora | Ocupación de mis eventos cada día de un mes |

## Reglas

- **Para publicar** hacen falta género, precio, aforo y fecha, y una cuenta de promotora activa.
- **El aforo** no puede bajar de las entradas vendidas. Al vender la última plaza el evento pasa a `SOLD_OUT`, y vuelve a `PUBLISHED` si se libera una o se amplía.
- **La sala se copia** al elegirla: si después cambia su ficha, el concierto anunciado no.
- **La rebaja** (`FlashDeal`) es por precio o por porcentaje, en el acto o a unas horas del concierto. La activa y la termina un job cada minuto.
- **Última hora** son los conciertos de las próximas 48 horas con plazas.
- **Terminar:** un job lo pasa a `FINISHED` a las 8 horas de empezar.
- **IVA de la entrada:** va dentro del precio, 10 % de serie. Cambiarlo no cambia lo que paga el fan.
- **Cancelar:** se hace desde su producción. También se puede si ya se dio por terminado sin haberse hecho.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `INVALID_TICKET_VAT_RATE` | 400 | El IVA de la entrada no es válido |
| `INCOMPLETE_EVENT` | 422 | Falta un dato obligatorio para publicar |
| `INVALID_EVENT_TRANSITION` | 422 | El estado no permite la operación |
| `CAPACITY_BELOW_SOLD` | 422 | El aforo nuevo es menor que lo vendido |
| `INCOMPLETE_SHOW` | 422 | La producción no tiene simulación o ficha de venta |
| `PROMOTER_NOT_ACTIVE` | 403 | La cuenta de la promotora no está activa |
| `EVENT_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- `revealAt` se guarda, pero no oculta nada.
