# Demanda por ciudad (Bring Them)

Los fans votan para que un artista venga a su ciudad. La promotora ve qué se pide y dónde antes de programar.

```mermaid
sequenceDiagram
    actor F as Fan
    actor P as Promotora
    participant D as discovery
    participant U as user
    participant PR as promoter
    participant DB as PostgreSQL
    F->>D: POST /discovery/bring-them/artists/{artistId}/votes
    D->>U: UserApi (su ciudad)
    D->>D: DemandVotePolicy (tamaño y tope diario)
    alt no puede votar
        D-->>F: 409, 422 o 429
    else puede
        D->>DB: voto activo, uno por persona y artista
        D--)D: DemandSignalRaisedEvent
        opt la ciudad llega a 25, 50, 100 o 250
            D->>DB: umbral, una sola vez
            D--)D: CityDemandThresholdReachedEvent
        end
        D-->>F: votos en su ciudad
    end
    P->>PR: GET /promoters/me/bring-them/demand
    PR->>DB: votos por artista en la ciudad
    PR-->>P: artistas más pedidos
```

## Módulos

- [`discovery`](../../src/main/java/com/gresk/modules/discovery/README.md): los votos, los umbrales y el mapa de demanda.
- [`user`](../../src/main/java/com/gresk/modules/user/README.md): la ciudad de quien vota.
- [`promoter`](../../src/main/java/com/gresk/modules/promoter/README.md): la demanda que ve la promotora.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): el artista y su popularidad.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /discovery/bring-them/artists/{artistId}/votes` | Con sesión | Pedir que un artista venga a mi ciudad |
| `DELETE /discovery/bring-them/artists/{artistId}/votes` | Con sesión | Retirar mi voto |
| `GET /discovery/bring-them/artists/{artistId}/me` | Con sesión | Mi voto y el puesto de mi ciudad |
| `GET /discovery/bring-them/artists/{artistId}/summary` | Con sesión | Cuánta gente pide a un artista |
| `GET /discovery/bring-them/artists/{artistId}/heatmap` | Con sesión | El mapa de demanda de un artista |
| `GET /promoters/me/bring-them/demand` | Promotora | Artistas que piden los fans de una ciudad |
| `GET /promoters/me/bring-them/milestones` | Promotora | Hitos de votos del último mes |

## Reglas

- **Un voto por persona y artista**, desde la ciudad de su perfil. Se puede retirar y volver a dar. Votar dos veces no cuenta dos.
- **10 votos al día** como mucho.
- **Solo artistas que no sean `ESTABLISHED`**: la idea es ayudar a los que empiezan.
- **Umbrales** de 25, 50, 100 y 250 votos por ciudad, una vez cada uno. El panel avisa durante un mes a las promotoras de esa ciudad y a la del artista.
- **El mapa** cuenta los votos de los últimos 28 días.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `CITY_REQUIRED_TO_VOTE` | 422 | No tiene ciudad en su perfil |
| `ARTIST_NOT_ELIGIBLE_FOR_DEMAND` | 409 | El artista ya es demasiado grande |
| `DEMAND_VOTE_RATE_LIMIT_EXCEEDED` | 429 | Más de 10 votos en un día |
| `ARTIST_NOT_FOUND` | 404 | El artista no existe |
