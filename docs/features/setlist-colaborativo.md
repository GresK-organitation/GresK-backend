# Setlist colaborativo

El público reconstruye qué canciones sonaron y la promotora lo da por definitivo.

```mermaid
sequenceDiagram
    actor F as Fan
    actor P as Promotora
    participant S as setlist
    participant E as event
    F->>S: POST /setlists/events/{eventId}/songs
    S->>E: EventApi (¿existe?)
    S-->>F: canción propuesta
    F->>S: POST /setlists/events/{eventId}/songs/{songId}/upvotes
    F->>S: GET /setlists/events/{eventId}
    S-->>F: de más a menos votada
    P->>S: POST /setlists/events/{eventId}/confirm
    S->>E: EventApi (¿es suyo?)
    S--)S: SetlistConfirmedEvent (nadie lo escucha aún)
```

## Módulos

- [`setlist`](../../src/main/java/com/gresk/modules/setlist/README.md): las canciones, los votos y el cierre.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): el concierto y de quién es.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /setlists/events/{eventId}` | Con sesión | El setlist de un concierto |
| `POST /setlists/events/{eventId}/songs` | Con sesión | Proponer una canción |
| `POST /setlists/events/{eventId}/songs/{songId}/upvotes` | Con sesión | Votar una canción |
| `POST /setlists/events/{eventId}/confirm` | Promotora | Cerrar el setlist de mi concierto |

## Reglas

- **Uno por concierto**, con 60 canciones como mucho.
- **Un voto por persona y canción.** Nadie edita ni borra la propuesta de otro.
- **Confirmado**, ya no admite canciones ni votos.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `INVALID_SETLIST` | 422 | Está cerrado, lleno o la canción no es válida |
| `SONG_ALREADY_UPVOTED` | 409 | Ya había votado esa canción |
| `SETLIST_SONG_NOT_FOUND` | 404 | La canción no existe |
| `SETLIST_NOT_FOUND` | 404 | El concierto aún no tiene setlist |

## Limitaciones conocidas

- No comprueba que quien propone haya ido al concierto.
