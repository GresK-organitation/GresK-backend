# Gestión de show y opciones de recinto

Una producción (`Show`) es el expediente interno de un concierto, de la idea a la liquidación. En pantalla, «opción» es lo que en el código se llama *hold*: la
reserva provisional del recinto.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant S as show
    participant V as venue
    participant E as event
    participant J as ShowHoldScheduler
    P->>S: POST /shows
    P->>S: PUT /shows/{showId}/venue
    S->>V: VenueApi (sala y aforo, se copian)
    P->>S: POST /shows/{showId}/simulate
    S-->>P: entradas para cubrir costes y resultado
    P->>S: POST /shows/{showId}/hold
    S-->>P: OPCION_HOLD con caducidad
    opt la opción caduca
        J->>S: cada minuto
        S->>S: vuelve a BORRADOR y pierde el recinto
    end
    P->>S: POST /shows/{showId}/confirm
    S->>V: ¿verificado por GresK?
    S-->>P: CONFIRMADO
    P->>S: PUT /shows/{showId}/listing
    P->>S: POST /shows/{showId}/open-sales
    S->>E: EventListingApi (publicar)
    P->>S: POST /shows/{showId}/start-execution
    P->>S: POST /shows/{showId}/finish
```

## Módulos

- [`show`](../../src/main/java/com/gresk/modules/show/README.md): la producción, su simulación, su estado y su bitácora.
- [`venue`](../../src/main/java/com/gresk/modules/venue/README.md): el catálogo de salas y sus aforos.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): la ficha de venta.
- [`expense`](../../src/main/java/com/gresk/modules/expense/README.md): cierra la producción y la da por liquidada.
- [`overview`](../../src/main/java/com/gresk/modules/overview/README.md): el expediente completo de la producción.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /shows` | Promotora | Crear una producción |
| `GET /shows` | Promotora | Mis producciones |
| `GET /shows/{showId}` | Promotora | Una producción |
| `PUT /shows/{showId}` | Promotora | Cambiar el nombre y la fecha |
| `POST /shows/{showId}/duplicate` | Promotora | Duplicar una producción |
| `PUT /shows/{showId}/venue` | Promotora | Elegir el recinto y su aforo |
| `POST /shows/{showId}/simulate` | Promotora | Simular la viabilidad |
| `POST /shows/{showId}/hold` | Promotora | Poner en opción |
| `POST /shows/{showId}/confirm` | Promotora | Confirmar |
| `PUT /shows/{showId}/listing` | Promotora | Guardar la ficha de venta |
| `POST /shows/{showId}/open-sales` | Promotora | Abrir la venta |
| `POST /shows/{showId}/start-execution` | Promotora | Empezar el día del concierto |
| `POST /shows/{showId}/finish` | Promotora | Dar el concierto por terminado |
| `POST /shows/{showId}/settle` | Promotora | Liquidar |
| `POST /shows/{showId}/cancel` | Promotora | Cancelar |
| `GET /shows/{showId}/timeline` | Promotora | Leer la bitácora |
| `POST /shows/{showId}/timeline` | Promotora | Apuntar algo en la bitácora |
| `GET /shows/{showId}/overview` | Promotora | Expediente de una producción |

## Reglas

- **Estados:** `BORRADOR` ⇄ `OPCION_HOLD` → `CONFIRMADO` → `EN_VENTA` → `EN_EJECUCION` → `FINALIZADO` → `LIQUIDADO`. Se puede cancelar hasta `EN_VENTA`.

  | Para… | Hace falta |
  |---|---|
  | Poner en opción | Recinto |
  | Confirmar | Fecha, recinto verificado por GresK y la opción sin caducar |
  | Abrir la venta | Simulación y ficha de venta |

- **Los datos, el recinto y la simulación** se editan hasta confirmar; la ficha de venta, hasta abrir la venta.
- **El recinto es una copia:** cambiar la ficha de la sala no cambia las producciones que ya la eligieron.
- **La bitácora** no se edita ni se borra.
- **Cancelar** cancela también su concierto: deja de venderse y las entradas pagadas quedan por devolver.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `INVALID_SHOW_STATUS_TRANSITION` | 422 | El estado no permite la operación |
| `INCOMPLETE_SHOW` | 422 | Falta un dato para dar el paso |
| `VENUE_HOLD_EXPIRED` | 409 | La opción ya ha caducado |
| `VENUE_CAPACITY_EXCEEDED` | 422 | Más entradas que el aforo elegido |
| `SHOW_ALREADY_SETTLED` | 409 | Ya está liquidada |
| `SHOW_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- La opción es interna: no avisa a la sala ni impide que otra promotora pida la misma fecha.
