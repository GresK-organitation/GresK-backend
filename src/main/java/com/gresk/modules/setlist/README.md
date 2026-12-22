# Módulo setlist

Responsabilidad: reconstruir entre el público qué canciones sonaron en cada concierto.

## Funcionalidades

- Proponer una canción, escrita a mano o elegida en Spotify.
- Votar las que han propuesto los demás.
- Ver el setlist, de más a menos votada.
- La promotora lo da por definitivo y queda cerrado.

## Modelo de dominio

- **`Setlist`** (agregado): uno por concierto, con 60 canciones como mucho. Nadie edita ni borra la propuesta de otro.
  - `SetlistSong`: la canción, quién la propuso y quién la ha votado, una vez por persona.
  - `SongTitle`: artista y título.

```mermaid
stateDiagram-v2
    [*] --> DRAFT: primera propuesta
    DRAFT --> DRAFT: proponer o votar
    DRAFT --> CONFIRMED: la promotora lo confirma
```

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `GetSetlistUseCase` | Persona con sesión | El setlist; vacío si nadie ha propuesto nada | — |
| `ProposeSetlistSongUseCase` | Fan | Añade una canción | — |
| `UpvoteSetlistSongUseCase` | Fan | Vota una canción | — |
| `ConfirmSetlistUseCase` | Promotora del evento | Lo cierra | `SetlistConfirmedEvent` |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/setlists/events/{eventId}` | Con sesión | El setlist |
| POST | `/api/v1/setlists/events/{eventId}/songs` | Con sesión | Proponer |
| POST | `/api/v1/setlists/events/{eventId}/songs/{songId}/upvotes` | Con sesión | Votar |
| POST | `/api/v1/setlists/events/{eventId}/confirm` | PROMOTER | Cerrar el de mi concierto |

Confirmar el de un evento ajeno responde 404, igual que si no existiera.

## Integración con otros módulos

- Usa `EventApi`: que el evento exista y de quién es.
- Publica `SetlistConfirmedEvent`, que todavía no escucha nadie. No ofrece `api` de consulta porque ningún módulo la necesita.

## Persistencia

`setlists`, `setlist_songs` y `setlist_song_upvotes`.

- Proponer, votar y confirmar bloquean el setlist: al acabar un concierto vota mucha gente a la vez y no se pierde ningún voto. Si
  dos personas proponen a la vez la primera canción, se abre un solo setlist con las dos.
- Las canciones se leen con el setlist y los votos en una consulta más.
- `version` e índices: V98.

## Adaptadores externos

Ninguno. El id de Spotify lo envía el cliente y no se comprueba.

## Jobs programados

Ninguno.

## Tests

- Dominio: `SetlistTest`.
- Casos de uso con el puerto en memoria: `SetlistServicesTest`.
- Web: `SetlistControllerTest`.
- Integración con PostgreSQL, con propuestas y votos a la vez: `SetlistVotingIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.setlist.**'
```

## Decisiones y limitaciones conocidas

- **No hace falta haber ido al concierto** ni que haya empezado para proponer o votar.
- **La misma canción se puede proponer dos veces**: no se detectan duplicados.
- **Un setlist confirmado no se puede reabrir.**
