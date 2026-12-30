# Descubrimiento y recomendación

Explora ayuda a encontrar artistas pequeños; Inicio recomienda conciertos y canciones a partir del perfil.

```mermaid
sequenceDiagram
    actor F as Fan
    participant D as discovery
    participant U as user
    participant E as event
    participant SP as Spotify
    participant DB as PostgreSQL
    Note over D,DB: Cada martes a las 3:00 se recalculan los perfiles y el GresK Score
    F->>D: GET /discovery/artists (filtros y orden)
    D->>DB: perfiles de descubrimiento
    D-->>F: página de artistas
    F->>D: GET /discovery/proximity/nearby
    D->>DB: conciertos dentro del radio
    opt no hay ninguno
        D->>DB: amplía el radio, dos veces como mucho
    end
    D->>SP: una canción por artista
    D-->>F: conciertos cercanos
    F->>D: POST /users/me/discoveries (guardar o escuchar)
    F->>U: GET /users/me/dashboard
    U->>E: EventCatalogApi (conciertos de su ciudad)
    U->>SP: canciones recomendadas
    U-->>F: perfil, conciertos y canciones
```

## Módulos

- [`discovery`](../../src/main/java/com/gresk/modules/discovery/README.md): Explora, el radar, el GresK Score y los descubrimientos de cada fan.
- [`user`](../../src/main/java/com/gresk/modules/user/README.md): el inicio del fan, con conciertos y canciones recomendados.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): el catálogo de artistas y cómo sale cada uno en Explora.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): los conciertos publicados.
- [`review`](../../src/main/java/com/gresk/modules/review/README.md): las notas de los artistas.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /discovery/artists` | Con sesión | Buscar artistas |
| `GET /discovery/artists/{artistId}` | Con sesión | La ficha de un artista |
| `GET /discovery/proximity/nearby` | Con sesión | Artistas que tocan cerca de un punto |
| `POST /users/me/discoveries` | Con sesión | Apuntar que he descubierto a un artista |
| `GET /users/me/discoveries` | Con sesión | Los artistas que he descubierto |
| `DELETE /users/me/discoveries/{artistId}/sources/{source}` | Con sesión | Quitar una acción, como «Guardar», de un descubrimiento |
| `GET /users/me/dashboard` | Fan | Mi inicio |
| `GET /artists/{artistId}/explore-profile` | Promotora | Ver cómo sale el artista en Explora |
| `PUT /artists/{artistId}/explore-profile` | Promotora | Cambiar cómo sale el artista en Explora |

## Reglas

- **Tamaño del artista** según su popularidad en Spotify: `MICRO` (menos de 15), `SMALL` (30), `EMERGING` (45), `GROWING` (60) y `ESTABLISHED`. Sin perfil, `NO_SPOTIFY`.
- **GresK Score**, de 0 a 10:

  | Parte | Peso | De qué sale |
  |---|---|---|
  | Comunidad | 40 % | Reseñas, votos de Bring Them y asistentes verificados |
  | Lo pequeño que es | 30 % | A menos popularidad en Spotify, más nota |
  | Directo | 20 % | Si tiene un concierto próximo |
  | Crecimiento | 10 % | Demanda de las 4 últimas semanas frente a las 4 anteriores |

- **Descubrimientos:** 50 nuevos al día como mucho. Se guarda qué tamaño tenía el artista entonces, para saber si ha crecido.
- **La promotora decide** si su artista sale en Explora, con qué ciudad y con qué etiquetas.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `DAILY_DISCOVERY_CAP_EXCEEDED` | 429 | Más de 50 descubrimientos en un día |
| `ARTIST_NOT_FOUND` | 404 | El artista no existe o no sale en Explora |

## Limitaciones conocidas

- Si Spotify no responde, el artista sale sin canción y el inicio sin canciones recomendadas.
- El score no se recalcula al momento: puede tener hasta una semana.
