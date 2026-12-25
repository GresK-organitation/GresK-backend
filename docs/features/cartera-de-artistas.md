# Cartera de artistas y EPK

Todo lo que la promotora necesita de un artista: ficha, equipo, músicos con su documentación, métricas y material de prensa (EPK).

```mermaid
sequenceDiagram
    actor P as Promotora
    actor X as Sala o prensa
    participant A as artist
    participant SP as Spotify
    participant IMG as Cloudinary
    participant JOB as Jobs
    P->>A: GET /artists/spotify/search
    A->>SP: buscar perfiles
    P->>A: POST /artists
    P->>A: POST /artists/{artistId}/epk (fichero)
    A->>IMG: subir el material
    P->>A: POST /artists/{artistId}/epk/{epkAssetId}/share-link
    A-->>P: enlace que caduca
    X->>A: GET /public/epk/{token}
    A-->>X: el material, sin cuenta
    JOB->>A: cada día a las 6:00, documentos por caducar
    A-->>P: aviso por correo
    JOB->>SP: cada 3 días, popularidad
```

## Módulos

- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): ficha, EPK, equipo, músicos, documentos y métricas.
- [`promoter`](../../src/main/java/com/gresk/modules/promoter/README.md): el email al que se avisa.
- [`overview`](../../src/main/java/com/gresk/modules/overview/README.md): los conciertos que se han hecho con el artista.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /artists` | Promotora | Dar de alta un artista |
| `GET /artists/me` | Promotora | Ver mi cartera |
| `GET /artists/{id}` | Promotora | Ver la ficha de un artista |
| `PUT /artists/{id}` | Promotora | Editar la ficha de un artista |
| `PATCH /artists/{id}/status` | Promotora | Cambiar el estado de un artista |
| `DELETE /artists/{id}` | Promotora | Borrar un artista |
| `GET /artists/spotify/search` | Promotora | Buscar un artista en Spotify |
| `GET /artists/{artistId}/spotify-metrics` | Promotora | Ver sus métricas de Spotify |
| `GET /artists/{artistId}/traction` | Promotora | Ver su tracción en Bandsintown |
| `GET /artists/{artistId}/epk` | Promotora | Ver los materiales de un artista |
| `POST /artists/{artistId}/epk` | Promotora | Subir un material |
| `POST /artists/{artistId}/epk/{epkAssetId}/versions` | Promotora | Subir otra versión de un material |
| `POST /artists/{artistId}/epk/{epkAssetId}/share-link` | Promotora | Crear un enlace público de descarga |
| `POST /artists/{artistId}/epk/share-link/{shareLinkId}/revoke` | Promotora | Retirar un enlace público |
| `GET /public/epk/{token}` | Cualquiera | Descargar un material compartido |
| `GET /artists/{artistId}/roster` | Promotora | Ver el equipo |
| `POST /artists/{artistId}/roster` | Promotora | Añadir a alguien al equipo |
| `GET /artists/{artistId}/band-members` | Promotora | Ver los músicos |
| `POST /artists/{artistId}/band-members` | Promotora | Añadir un músico |
| `PUT /artists/{artistId}/band-members/{bandMemberId}/documents` | Promotora | Añadir o renovar un documento |
| `GET /artists/{artistId}/tour-history` | Promotora | Ver cómo fueron los conciertos de un artista conmigo |

## Reglas

- **Cada promotora tiene su propia ficha** de un artista, aunque otra trabaje con el mismo grupo, y las dos pueden vincularla a su perfil de Spotify.
- **El EPK va por versiones** que no se sobrescriben. Un enlace da acceso a una versión y deja de valer al caducar, al llegar a su máximo de descargas o al retirarlo.
- **Documentos:** uno por tipo y músico. Se avisa una vez por documento y fecha; el aviso nunca lleva el número.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `ARTIST_ALREADY_EXISTS` | 409 | Ya hay un artista con ese contacto |
| `SPOTIFY_PROFILE_ALREADY_LINKED` | 409 | La promotora ya tiene otro artista con ese perfil de Spotify |
| `EPK_ASSET_ARCHIVED` | 409 | El material está archivado |
| `EPK_SHARE_LINK_EXPIRED` | 410 | El enlace ha caducado o ha agotado sus descargas |
| `EPK_SHARE_LINK_REVOKED` | 410 | El enlace se ha retirado |
| `EPK_SHARE_LINK_NOT_FOUND` | 404 | El enlace no existe |
| `ARTIST_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- La audiencia por ciudad sale vacía: Bandsintown no la da.
