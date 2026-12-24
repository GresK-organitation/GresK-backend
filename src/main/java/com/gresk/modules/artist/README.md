# Módulo artist

Responsabilidad: la cartera de artistas de cada promotora, con todo lo que necesita para contratarlos, moverlos y darlos a conocer.

## Funcionalidades

Para la promotora:

- Dar de alta artistas, vincularlos a su perfil de Spotify y ver de un vistazo su próximo concierto y lo que tiene pendiente.
- Guardar su material de prensa (EPK) por versiones y compartirlo con un enlace que caduca.
- Tener a mano a su equipo (management, booking, técnicos) y a sus músicos, con la documentación para viajar.
- Recibir un aviso cuando un documento de un músico está a punto de caducar.
- Consultar su popularidad en Spotify, sus seguidores en Bandsintown y los conciertos que ha hecho con ella.
- Decidir cómo sale el artista en Explora, o que no salga.

Para quien recibe un enlace del EPK: descargar el material sin tener cuenta.

## Modelo de dominio

Un subpaquete por subdominio en cada capa: `profile`, `epk`, `roster`, `documents`, `metrics` y `explore`.

- **`Artist`** (agregado): la ficha y su estado. Cada promotora tiene su propia ficha, aunque otra trabaje con el mismo grupo.
  - `ArtistFee`: el caché en texto libre, del que saca el rango mínimo y máximo.
  - `SocialLinks` solo admite direcciones web y `SpotifyProfile` no guarda nada si no hay id.
- **`EpkAsset`** (agregado): un material y sus versiones, que no se sobrescriben. Archivado no admite versiones nuevas.
- **`EpkShareLink`** (agregado): da acceso a una versión concreta. Deja de valer al caducar, al llegar a su máximo de descargas o al
  retirarlo.
- **`BandMember`** (agregado): un músico y sus documentos, uno por tipo. Renovar un documento sustituye al anterior.
- **`RosterMember`** (agregado): un contacto del equipo y sus datos de facturación. No se borra: se desactiva.
- **`DocumentExpiryAlert`** (agregado): el aviso de un documento y una fecha de caducidad. Su texto nunca lleva el número.
- **`ArtistMetricsSnapshot`** y **`ArtistTractionSnapshot`**: una medición por artista y día. No se modifican.
- **`ArtistExploreProfile`**: visibilidad, ciudad, hasta 3 etiquetas de estilo y hasta 2 «suena a».

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateArtistUseCase` | Promotora | Da de alta un artista, con foto opcional | — |
| `ListMyArtistsUseCase` | Promotora | Su cartera por páginas, con la actividad de cada artista | — |
| `GetArtistUseCase` | Promotora | Una ficha | — |
| `UpdateArtistStatusUseCase` | Promotora | Cambia el estado | — |
| `DeleteArtistUseCase` | Promotora | Borra el artista y lo que cuelga de él | — |
| `SearchSpotifyArtistsUseCase` | Promotora | Hasta 5 perfiles de Spotify para vincular | — |
| `UploadEpkAssetUseCase`, `AddEpkAssetVersionUseCase` | Promotora | Sube un material o una versión nueva | — |
| `ListEpkAssetsUseCase`, `ArchiveEpkAssetUseCase` | Promotora | Lista o archiva materiales | — |
| `GenerateEpkShareLinkUseCase`, `RevokeEpkShareLinkUseCase` | Promotora | Crea o retira un enlace | — |
| `ResolvePublicEpkDownloadUseCase` | Cualquiera con el enlace | Cuenta la descarga y da la dirección del fichero | — |
| `AddRosterMemberUseCase`, `UpdateRosterMemberUseCase`, `DeactivateRosterMemberUseCase`, `ListRosterMembersUseCase` | Promotora | El equipo del artista | — |
| `AddBandMemberUseCase`, `ListBandMembersUseCase`, `UpdateBandMemberDocumentUseCase` | Promotora | Los músicos y sus documentos | — |
| `ListDocumentExpiryAlertsUseCase`, `MarkDocumentExpiryAlertReadUseCase` | Promotora | Sus avisos de caducidad | — |
| `GetArtistSpotifyMetricsUseCase`, `GetArtistTractionUseCase` | Promotora | La última medición | — |
| `GetArtistTourHistoryUseCase` | Promotora | Los conciertos pasados del artista con ella | — |
| `GetArtistExploreProfileUseCase`, `UpdateArtistExploreProfileUseCase` | Promotora | Cómo sale en Explora | — |
| `CheckDocumentExpiryUseCase` | Job | Avisa de lo que caduca en 90 días o ya ha caducado | — |
| `CollectArtistMetricsUseCase`, `CollectArtistTractionUseCase` | Job | Mide en Spotify y en Bandsintown | — |
| `PurgeArtistSnapshotsUseCase` | Job | Borra mediciones de más de un año | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/artists` | PROMOTER | Alta (`multipart`: `data` e `image`) |
| GET | `/api/v1/artists/me?page=&size=` | PROMOTER | Mi cartera, paginada |
| GET, DELETE | `/api/v1/artists/{id}` | PROMOTER | Ver o borrar |
| PATCH | `/api/v1/artists/{id}/status` | PROMOTER | Cambiar el estado |
| GET | `/api/v1/artists/spotify/search?name=` | PROMOTER | Sugerencias de Spotify |
| GET | `/api/v1/artists/{artistId}/spotify-metrics`, `/traction`, `/tour-history` | PROMOTER | Mediciones e historial |
| GET, PUT | `/api/v1/artists/{artistId}/explore-profile` | PROMOTER | Perfil de Explora |
| GET, POST | `/api/v1/artists/{artistId}/epk` | PROMOTER | Listar o subir material |
| POST | `/api/v1/artists/{artistId}/epk/{epkAssetId}/versions` | PROMOTER | Versión nueva |
| POST | `/api/v1/artists/{artistId}/epk/{epkAssetId}/archive` | PROMOTER | Archivar |
| POST | `/api/v1/artists/{artistId}/epk/{epkAssetId}/share-link` | PROMOTER | Crear enlace |
| POST | `/api/v1/artists/{artistId}/epk/share-link/{shareLinkId}/revoke` | PROMOTER | Retirar enlace |
| GET | `/api/v1/public/epk/{token}` | Público | Redirige al fichero; 410 si ya no vale |
| GET, POST | `/api/v1/artists/{artistId}/roster` | PROMOTER | Equipo |
| PUT | `/api/v1/artists/{artistId}/roster/{rosterMemberId}` | PROMOTER | Editar contacto |
| POST | `/api/v1/artists/{artistId}/roster/{rosterMemberId}/deactivate` | PROMOTER | Desactivar contacto |
| GET, POST | `/api/v1/artists/{artistId}/band-members` | PROMOTER | Músicos |
| PUT | `/api/v1/artists/{artistId}/band-members/{bandMemberId}/documents` | PROMOTER | Añadir o renovar un documento |
| GET | `/api/v1/promoter/document-expiry-alerts?page=&size=` | PROMOTER | Mis avisos, paginados |
| PATCH | `/api/v1/promoter/document-expiry-alerts/{alertId}/read` | PROMOTER | Marcar como leído |

Lo que es de otra promotora responde 404. El enlace público está justificado en
[`security.md`](../../../../../../../docs/security.md).

## Integración con otros módulos

- **Ofrece** `ArtistApi` (datos, propiedad y búsqueda de una ficha), `ArtistTeamApi` (músicos y representación) y `ArtistCatalogApi` (el
  catálogo que ven los fans).
- **Usa** `PromoterApi` (email del aviso), `SystemEmailApi`, y para el historial de conciertos `EventCatalogApi`, `ContractApi` y
  `TicketApi`.
- No publica ni escucha eventos.

## Persistencia

| Tabla | Migración |
|---|---|
| `artists`, `artist_metrics_snapshot` | V4 |
| `epk_asset`, `epk_share_link` | V21 |
| `roster_member` | V22 |
| `band_member` | V23 |
| `document_expiry_alert` | V24 |
| `artist_traction_snapshot` | V25 |
| `artist_explore_profile` | V81 |

V99 añade `version` a las tablas que se modifican y no la tenían, y los índices que faltaban. V100 impide dos avisos del mismo
documento y fecha. Las mediciones no llevan `version` porque no se modifican: son únicas por artista y día.

El resumen de la cartera (`ArtistSummaryPersistenceAdapter`) lee con una sola consulta SQL tablas de `event`, `booking` y
`contract`. Es de solo lectura y evita varias llamadas por artista en cada página.

## Adaptadores externos

| Servicio | Para qué | Variables | Si falla |
|---|---|---|---|
| Spotify | Buscar perfiles y medir popularidad | `SPOTIFY_CLIENT_ID`, `SPOTIFY_CLIENT_SECRET` | No hay sugerencias y el alta sigue; ese día no se mide |
| Bandsintown | Medir seguidores | `BANDSINTOWN_APP_ID` | Ese día no se mide |
| Cloudinary | Fotos y material | Las de `shared` | La subida falla y no se guarda nada |

Tiempos límite, reintentos y circuit breaker en [`external-clients.md`](../../../../../../../docs/engineering/external-clients.md).

## Jobs programados

Todos en hora de Madrid y con ShedLock.

| Job | Cuándo | Por qué se puede repetir |
|---|---|---|
| `artist-document-expiry` | Cada día a las 6:00 | Un aviso por documento y fecha, aunque ya se haya leído |
| `artist-collect-metrics` | Cada 3 días a las 3:00 | Se salta los artistas medidos ese día |
| `artist-collect-traction` | Cada 3 días a las 5:00 | Igual |
| `artist-purge-snapshots` | El día 1 a las 4:00 | Borrar lo ya borrado no hace nada |

Un artista o un músico que falla no para a los demás.

## Tests

- Dominio: `ArtistFeeTest`, `ArtistValuesTest`, `EpkModelTest`, `ArtistExploreProfileTest`.
- Casos de uso con los puertos en memoria: un `*ServicesTest` por subdominio.
- Web y clientes externos: `ArtistControllersTest`, `ArtistAdaptersTest`.
- Integración con PostgreSQL: `ArtistWorkflowIT` (recorrido completo, propiedad y simultaneidad) y `ArtistListIT` (cartera).

```bash
./mvnw test -Dtest='com.gresk.modules.artist.**'
```

## Decisiones y limitaciones conocidas

- **La ficha no se puede editar** después del alta: solo cambian el estado y el perfil de Explora.
- **Un perfil de Spotify solo se puede vincular una vez en todo Gresk**, aunque dos promotoras trabajen con el mismo grupo.
- **El contacto repetido** se comprueba al dar de alta, sin índice único: dos altas simultáneas podrían pasar.
- **Puede haber varios contactos principales** en el equipo de un artista.
- **La audiencia por ciudad sale vacía**: Bandsintown no la da y no hay pantalla para escribirla.
- **Al borrar un artista**, su foto y su material se quedan en Cloudinary.
