# Módulo discovery

Responsabilidad: que la gente encuentre artistas que aún no conoce, cerca o lejos, y pueda pedir que vengan a su ciudad.

## Funcionalidades

- **Explora:** buscar artistas por género, tamaño, ciudad, conciertos o reseñas, y ordenarlos por el GresK Score.
- **Radar:** quién toca cerca de un punto, con una canción para escucharlo. Si no hay nadie, amplía el radio y lo avisa.
- **Bring Them:** votar para que un artista venga a tu ciudad y ver en qué ciudades lo piden.
- **Mis descubrimientos:** a quién has descubierto, qué tamaño tenía entonces y si ha crecido desde ese día.

## Modelo de dominio

- **`ArtistDiscoveryProfile`**: lo que Explora sabe de un artista. Es una foto que los jobs vuelven a calcular.
  - `SizeTier`: el tamaño, según su popularidad en Spotify.
  - `DiscoveryScoreFormulas`: el GresK Score, de 0 a 10. Pesa la comunidad en GresK (40 %), lo pequeño que es (30 %), si
    tiene conciertos (20 %) y si crece la demanda (10 %).
- **`DemandSignal`** (agregado): el voto de una persona por un artista. Hay uno por pareja; se retira y se vuelve a dar.
  - `DemandCity`: la ciudad desde la que se vota, con coordenadas si está en el catálogo `geo_cities`.
  - `DemandVotePolicy`: el tope diario, los umbrales por ciudad y a quién se puede votar.
- **`UserArtistDiscovery`** (agregado): un artista descubierto por una persona, con las acciones que lo cuentan (`DiscoverySource`).
  - `EarlyStamp`: `GREW` si ha crecido desde entonces; `ATTENDED` si además lo ha visto en directo.
- **`NearbyFilters`** y **`DiscoveryFilters`**: lo que se busca en el radar y en Explora.

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: votar
    ACTIVE --> WITHDRAWN: retirar
    WITHDRAWN --> ACTIVE: volver a votar, desde la ciudad actual
```

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `SearchDiscoveryArtistsUseCase` | Fan | Busca artistas con los filtros de Explora | — |
| `GetArtistDiscoveryDetailUseCase` | Fan | La ficha de un artista, con sus conciertos y sus notas | — |
| `SearchNearbyArtistsUseCase` | Fan | El radar | — |
| `RaiseDemandSignalUseCase` | Fan | Vota que un artista venga a su ciudad | `DemandSignalRaisedEvent`, `CityDemandThresholdReachedEvent` |
| `WithdrawDemandSignalUseCase` | Fan | Retira el voto | `DemandSignalWithdrawnEvent` |
| `GetArtistDemandHeatmapUseCase` | Fan | Votos por ciudad de un artista | — |
| `GetArtistDemandSummaryUseCase` | Fan | Votos activos de un artista | — |
| `GetMyDemandUseCase` | Fan | Si ha votado y en qué puesto está su ciudad | — |
| `RegisterDiscoveryUseCase` | Fan | Apunta un descubrimiento, o le suma una acción | — |
| `RemoveDiscoverySourceUseCase` | Fan | Quita una acción; el descubrimiento se conserva | — |
| `ListMyDiscoveriesUseCase` | Fan | Sus descubrimientos | — |
| `RecalculateAllDiscoveryProfilesUseCase` | Sistema | Recalcula todos los perfiles | — |
| `RefreshUpcomingEventFlagsUseCase` | Sistema | Pone al día el próximo concierto | — |
| `EnrichArtistsWithMusicBrainzUseCase` | Sistema | Completa país, ciudad y año de inicio | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/discovery/artists` | Con sesión | Explora, por páginas |
| GET | `/api/v1/discovery/artists/{artistId}` | Con sesión | La ficha |
| GET | `/api/v1/discovery/proximity/nearby` | Con sesión | El radar: de 200 m a 10 km y 100 resultados como mucho |
| POST | `/api/v1/discovery/bring-them/artists/{artistId}/votes` | Con sesión | Votar |
| DELETE | `/api/v1/discovery/bring-them/artists/{artistId}/votes` | Con sesión | Retirar el voto |
| GET | `/api/v1/discovery/bring-them/artists/{artistId}/heatmap` | Con sesión | Votos por ciudad |
| GET | `/api/v1/discovery/bring-them/artists/{artistId}/summary` | Con sesión | Votos activos |
| GET | `/api/v1/discovery/bring-them/artists/{artistId}/me` | Con sesión | Mi voto |
| GET | `/api/v1/users/me/discoveries` | Con sesión | Mis descubrimientos, por páginas |
| POST | `/api/v1/users/me/discoveries` | Con sesión | Apuntar uno: 201 si es nuevo, 200 si ya estaba |
| DELETE | `/api/v1/users/me/discoveries/{artistId}/sources/{source}` | Con sesión | Quitar una acción |

Errores propios: 409 `ARTIST_NOT_ELIGIBLE_FOR_DEMAND`, 422 `CITY_REQUIRED_TO_VOTE`, 429 `DEMAND_VOTE_RATE_LIMIT_EXCEEDED` y
429 `DAILY_DISCOVERY_CAP_EXCEEDED`.

## Integración con otros módulos

- Usa `ArtistApi` y `ArtistCatalogApi` (artistas y su popularidad), `EventCatalogApi` (conciertos), `ReviewApi` (notas) y
  `UserApi` (la ciudad de quien vota).
- Publica sus eventos en `api.event`; todavía no los escucha nadie. No ofrece `api` de consulta.
- Explora, el radar y el score leen por SQL tablas de `artist`, `event`, `review` y `ticket`, solo lectura: filtrar y ordenar
  por varias a la vez no se puede hacer pidiéndolas una a una.

## Persistencia

`artist_discovery_profile`, `artist_demand_signals`, `city_demand_thresholds`, `user_artist_discovery`,
`user_artist_discovery_sources` y `geo_cities`.

- Votar, retirar y apuntar un descubrimiento van en fila por persona (`UserTurnPort`): dos toques seguidos no chocan ni se
  saltan el tope.
- Un umbral de ciudad se guarda con `ON CONFLICT DO NOTHING`: lo anuncia solo quien llega primero.
- `geo_cities` es un catálogo fijo y los umbrales solo se añaden, así que no llevan `version`. El resto e índices: V101.

## Adaptadores externos

- **Spotify** (`SpotifyLinkedTrackAdapter`): la canción del radar. Si falla, el artista sale sin canción.
- **MusicBrainz** (`MusicBrainzLookupAdapter`): país, ciudad y año. Si falla, se intenta el mes siguiente.

## Jobs programados

| Job | Cuándo (Madrid) | Qué hace |
|---|---|---|
| `discovery-recalculate-profiles` | Martes, 3:00 | Recalcula todos los perfiles |
| `discovery-refresh-event-flags` | Cada día, 6:00 | Solo el próximo concierto |
| `discovery-musicbrainz-enrich` | Día 1, 4:00 | Datos de MusicBrainz de quien no los tiene |

Los tres usan ShedLock, se pueden repetir y siguen aunque un artista falle.

## Tests

- Dominio: `ArtistDiscoveryProfileTest`, `DiscoveryScoreFormulasTest`, `SizeTierTest`, `DemandSignalTest`, `DemandVotePolicyTest`,
  `UserArtistDiscoveryTest`, `NearbyFiltersTest` y `DiscoveryFiltersTest`.
- Casos de uso con los puertos en memoria: `DemandServicesTest`, `CollectionServicesTest`, `SearchNearbyArtistsServiceTest`,
  `GetArtistDiscoveryDetailServiceTest` y `DiscoveryProfileJobsTest`.
- Web: `DiscoveryControllersTest`. Cliente externo: `MusicBrainzLookupAdapterTest`.
- Integración con PostgreSQL: `DiscoverySearchIT`, `NearbyRadarIT`, `DemandVotingIT`, `UserDiscoveriesIT` y `DiscoveryJobsIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.discovery.**'
```

## Decisiones y limitaciones conocidas

- **Un artista recién dado de alta no tiene perfil** hasta el siguiente recálculo: sale con score 0 y sin tamaño.
- **El tope diario cuenta los votos dados, no los activos.** Retirar uno no deja votar a otro ese día.
- **Se puede votar desde una ciudad que no está en el catálogo**, pero no sale en el mapa.
- **`user_artist_discovery` no tiene claves foráneas**: al borrar un artista o una cuenta quedan filas sin dueño.
- **`top_demand_city` y `top_demand_city_votes`** no se rellenan nunca; se pueden borrar en la fase de consolidación.
