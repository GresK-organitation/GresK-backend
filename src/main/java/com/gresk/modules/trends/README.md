# Módulo trends

Responsabilidad: enseñar qué se mueve en la música en directo, con clasificaciones propias y con lo que cuentan los medios.

Las rutas y la pantalla se siguen llamando «tendencias».

## Funcionalidades

- **Cualquiera, sin cuenta:** ver los artistas mejor valorados y más comentados, las salas más visitadas, los conciertos que más se comentan y
  más se llenan, los géneros que crecen, y las crónicas de los medios, con enlace a su web.
- **Admin:** añadir un medio por su feed, aprobarlo o rechazarlo, y ocultar una crónica.

## Modelo de dominio

- **`FeedSource`** (agregado): un medio. Empieza pendiente y solo se lee mientras está aprobado. Uno rechazado se puede aprobar después.
- **`Chronicle`** (agregado): un artículo. Tiene título, un extracto de 220 caracteres como mucho (`ChronicleExcerpt`), el medio y el enlace. Nunca
  se guarda el artículo entero. Si se oculta, no vuelve aunque siga en el feed.
- **`FeedEntry`**: lo que trae un feed. Sin título o sin un enlace web no se publica.
- **`Period`**: `[desde, hasta)`, así que lo que cae justo en el cambio cuenta una vez. Se redondea a tramos de 5 minutos, lo que dura la caché.
- **`GenreTrend`**: cuánto crece un género entre dos periodos.

## Casos de uso

Ninguno publica eventos.

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `GetTopRatedArtistsUseCase`, `GetMostReviewedArtistsUseCase`, `GetMostVisitedVenuesUseCase`, `GetMostDiscussedEventsUseCase`, `GetHighestSellThroughUseCase`, `GetTrendingGenresUseCase` | Cualquiera | Las clasificaciones | — |
| `ListPublishedChroniclesUseCase` | Cualquiera | Las crónicas, la más reciente primero | — |
| `RegisterFeedSourceUseCase`, `ListFeedSourcesUseCase`, `ReviewFeedSourceUseCase` | Admin | Añadir, listar y aprobar o rechazar medios | — |
| `HideChronicleUseCase` | Admin | Retira una crónica | — |
| `IngestChroniclesUseCase` | Job | Lee los medios aprobados | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/tendencias/artists/{top-rated, most-reviewed}` | Público | Artistas |
| GET | `/api/v1/tendencias/venues/most-visited` | Público | Salas |
| GET | `/api/v1/tendencias/events/{most-discussed, highest-sell-through}` | Público | Conciertos |
| GET | `/api/v1/tendencias/genres/trending` | Público | Géneros, comparando dos periodos |
| GET | `/api/v1/tendencias/chronicles` | Público | Crónicas, paginado |
| POST, GET | `/api/v1/tendencias/admin/feed-sources` | `ADMIN` | Añadir un medio; listado paginado |
| PUT | `/api/v1/tendencias/admin/feed-sources/{id}/{approve, reject}` | `ADMIN` | Aprobar; rechazar |
| PUT | `/api/v1/tendencias/admin/chronicles/{id}/hide` | `ADMIN` | Ocultar una crónica |

Las clasificaciones no van por páginas: son los primeros `limit`, de 1 a 100.

## Integración con otros módulos

- No tiene `api`: nadie necesita nada de este módulo.
- `TrendsQueryAdapter` lee con SQL propio, sin escribir, `events`, `event_genres`, `event_artists`, `reviews`, `tickets`, `artists` y
  `artist_explore_profile`. Son recuentos sobre todos los datos: por las `api` habría que traerlos enteros.
- No publica ni escucha eventos.

## Persistencia

`feed_sources` y `chronicles` (V15). V120 les añade `version`, oculta las crónicas cuyo enlace no era una web, corrige las fechas futuras y crea
`idx_events_event_date`, por la que buscan las clasificaciones.

## Adaptadores externos

Los feeds, RSS o Atom, de los medios aprobados. No hacen falta claves. Los límites están en `gresk.trends.feeds`, en `application.yml`: 30 entradas,
3 s para conectar, 5 s sin recibir nada, 15 s en total, 5 MB y 5 redirecciones.

Lo que llega es de un tercero y se trata como tal:

- El HTML se limpia con jsoup y una lista blanca, y solo queda texto.
- No se admite `DOCTYPE`, así que un feed no puede leer ficheros del servidor.
- No se abre una dirección interna, tampoco al seguir una redirección.
- Si un medio falla, se apunta y se sigue con el siguiente. No consta como leído.

## Jobs programados

| Job | Cada | Qué hace si se repite |
|---|---|---|
| `IngestChroniclesJob` | 30 min | Nada: antes de guardar mira qué identificadores y enlaces ya tiene, también los ocultos |

Cada medio se guarda en su transacción, y la descarga va fuera de ella. `trends-ingest-chronicles` es su nombre en ShedLock.

## Tests

- Dominio: `ChronicleTest`, `FeedSourceTest`, `RankingsTest`. Casos de uso con los puertos en memoria: `IngestChroniclesServiceTest`,
  `TrendsServicesTest`. Web: `TrendsControllersTest`.
- Feeds contra WireMock, también lentos, enormes y con trampa: `RssFeedReaderAdapterTest`.
- Integración con PostgreSQL: `TrendsIT`, `ChroniclesIT`, `TrendsMigrationIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.trends.**'
```

## Decisiones y limitaciones conocidas

- **Una reseña cuenta para todo el cartel.** Se escribe sobre la noche, no sobre cada artista: un telonero sube con la nota del cabeza de cartel.
- **Las salas se agrupan por su nombre**, sin mirar mayúsculas: dos salas que se llamen igual en ciudades distintas se suman.
- **Aprobar un medio publica todo lo que traiga**, sin revisar cada artículo.
- **Rechazar un medio no retira lo ya publicado**: se oculta una a una.
- **Los datos pueden tener hasta 5 minutos.** Cada instancia tiene su caché.
- **Un dominio que cambie de dirección entre la comprobación y la conexión** podría saltarse el filtro de direcciones internas. Solo un admin
  registra medios; si algún día lo hacen otros, hay que cerrarlo en la red.
