# Pasaporte e insignias

Cada concierto al que se entra deja un sello. Los sellos suben de nivel, dan insignias y abren el acceso anticipado.

```mermaid
sequenceDiagram
    actor F as Fan
    actor P as Promotora
    participant T as ticket
    participant PA as passport
    participant E as event
    participant DB as PostgreSQL
    T--)PA: TicketUsedEvent (entrada escaneada)
    PA->>E: EventApi (datos del concierto)
    PA->>DB: sello, uno por entrada
    alt el sello ya existía
        PA->>PA: no hace nada más
    else sello nuevo
        PA->>DB: nivel e insignias
        PA--)PA: StampEarnedEvent (nadie lo escucha aún)
    end
    F->>PA: GET /users/me/passport
    P->>PA: PUT /events/{eventId}/early-access (nivel y cupo)
    F->>PA: POST /events/{eventId}/early-access/redeem
    PA-->>F: canjeado, o el motivo por el que no
```

## Módulos

- [`passport`](../../src/main/java/com/gresk/modules/passport/README.md): sellos, nivel, insignias y acceso anticipado.
- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): avisa de cada entrada escaneada.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): los datos del concierto que se copian en el sello.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /users/me/passport` | Con sesión | Mi pasaporte |
| `GET /events/{eventId}/early-access` | Cualquiera | El acceso anticipado de un evento, y si ya lo he canjeado |
| `PUT /events/{eventId}/early-access` | Promotora | Configurar el acceso anticipado de un evento mío |
| `POST /events/{eventId}/early-access/redeem` | Con sesión | Canjear el acceso anticipado |
| `POST /passport/stamps/{stampId}/revoke` | Admin | Retirar un sello |

## Reglas

- **Nivel por sellos activos:** Bronce 0, Plata 3, Oro 8 y Platino 15.
- **Insignias:** `FIRST_CONCERT` (primer sello), `LOCAL_GUARDIAN` (3 conciertos con aforo de 300 o menos), `NOMAD` (3 ciudades) y `EARLY_DISCOVERER` (ver a un artista pequeño descubierto antes en Explora).
- **Retirar un sello** (solo un administrador) puede bajar el nivel. Las insignias no se pierden.
- **El sello es una foto fija** del concierto: no cambia si después se edita el evento.
- **Acceso anticipado:** mientras está activo solo compra quien lo ha canjeado. Al desactivarlo se abre la venta a todos.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `EARLY_ACCESS_NOT_CONFIGURED` | 404 | Ese concierto no tiene acceso anticipado |
| `EARLY_ACCESS_NOT_ELIGIBLE` | 403 | El nivel no llega al mínimo |
| `EARLY_ACCESS_QUOTA_EXCEEDED` | 422 | El cupo está lleno |
| `EARLY_ACCESS_ALREADY_REDEEMED` | 409 | Ya lo había canjeado |
| `STAMP_ALREADY_REVOKED` | 409 | El sello ya estaba retirado |
| `STAMP_NOT_FOUND` | 404 | El sello no existe |

## Limitaciones conocidas

- El acceso anticipado no se abre solo a una hora: lo desactiva la promotora.
