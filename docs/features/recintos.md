# Catálogo y verificación de recintos

Las salas son comunes a todas las promotoras. Cualquiera propone una; GresK la verifica una vez y desde entonces sirve para confirmar conciertos.

```mermaid
sequenceDiagram
    actor P as Promotora
    actor A as Admin
    participant V as venue
    participant G as Google Places
    participant S as show
    P->>V: GET /venues/search
    V->>V: salas del catálogo
    V->>G: sugerencias de fuera
    V-->>P: resultados
    P->>V: POST /venues (propuesta)
    P->>V: POST /venues/{venueId}/capacity-configurations
    A->>V: PUT /venues/{venueId}/license
    A->>V: PUT /venues/{venueId}/evacuation-plan
    A->>V: POST /venues/{venueId}/verify
    P->>S: POST /shows/{showId}/confirm
    S->>V: VenueApi (¿está verificada?)
```

## Módulos

- [`venue`](../../src/main/java/com/gresk/modules/venue/README.md): la ficha técnica y las notas privadas de cada promotora.
- [`show`](../../src/main/java/com/gresk/modules/show/README.md): usa la sala y su aforo en las producciones.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): copia los datos de la sala en el concierto.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /venues/search` | Promotora | Buscar una sala para darla de alta |
| `GET /venues` | Promotora o Admin | Catálogo de salas |
| `GET /venues/{venueId}` | Promotora o Admin | Ficha de una sala |
| `GET /venues/{venueId}/summary` | Con sesión | Nombre y dirección de una sala |
| `POST /venues` | Promotora o Admin | Dar de alta una sala |
| `POST /venues/{venueId}/capacity-configurations` | Promotora o Admin | Añadir un aforo |
| `PUT /venues/{venueId}/curfew` | Promotora o Admin | Cambiar la hora límite y el ruido máximo |
| `PUT /venues/{venueId}/loading-dock` | Promotora o Admin | Cambiar los datos de carga y descarga |
| `PUT /venues/{venueId}/license` | Admin | Guardar una licencia |
| `PUT /venues/{venueId}/evacuation-plan` | Admin | Cambiar el plan de evacuación |
| `POST /venues/{venueId}/verify` | Admin | Verificar una sala |
| `GET /venues/{venueId}/profile` | Promotora | Mis notas de una sala |
| `PUT /venues/{venueId}/profile` | Promotora | Guardar mis notas de una sala |

## Reglas

- **Quién edita:** la promotora que la propuso, hasta que GresK la verifica. La licencia y el plan de evacuación son siempre de GresK.
- **Los aforos** tienen un código único dentro de cada sala (pista, sentados…).
- **Las notas** (contacto, comentarios y etiquetas) son privadas de cada promotora.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `VENUE_NOT_EDITABLE` | 403 | Ya está verificada o la propuso otra promotora |
| `DUPLICATE_CAPACITY_CONFIGURATION` | 409 | Ya hay un aforo con ese código |
| `CAPACITY_CONFIGURATION_NOT_FOUND` | 404 | El aforo elegido no existe |
| `INVALID_VENUE_DATA` | 400 | Un dato de la ficha no es válido |
| `VENUE_NOT_FOUND` | 404 | La sala no existe |

## Limitaciones conocidas

- Si Google Places no responde, solo salen las salas del catálogo.
