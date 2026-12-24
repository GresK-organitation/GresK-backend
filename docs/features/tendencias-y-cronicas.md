# Tendencias y crónicas

Qué se mueve en la música en directo: clasificaciones con los datos de GresK y crónicas de medios, con enlace a su web. Se ve sin cuenta.

```mermaid
sequenceDiagram
    actor A as Admin
    actor X as Cualquiera
    participant T as trends
    participant M as Medio (RSS o Atom)
    participant DB as PostgreSQL
    A->>T: POST /tendencias/admin/feed-sources
    T-->>A: medio pendiente
    A->>T: PUT /tendencias/admin/feed-sources/{id}/approve
    loop cada 30 minutos, cada medio aprobado
        T->>M: descarga el feed, fuera de la transacción
        T->>T: limpia el HTML y corta el extracto
        T->>DB: solo las crónicas nuevas
    end
    X->>T: GET /tendencias/chronicles
    X->>T: GET /tendencias/artists/top-rated
    T-->>X: resultado, en caché 5 minutos
    A->>T: PUT /tendencias/admin/chronicles/{id}/hide
```

## Módulos

- [`trends`](../../src/main/java/com/gresk/modules/trends/README.md): los medios, las crónicas y las clasificaciones. Lee con SQL, sin escribir, tablas de `artist`, `event`, `review` y `ticket`.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /tendencias/chronicles` | Cualquiera | Crónicas publicadas |
| `GET /tendencias/artists/top-rated` | Cualquiera | Artistas mejor valorados |
| `GET /tendencias/artists/most-reviewed` | Cualquiera | Artistas con más reseñas |
| `GET /tendencias/venues/most-visited` | Cualquiera | Salas más visitadas |
| `GET /tendencias/events/most-discussed` | Cualquiera | Conciertos más comentados |
| `GET /tendencias/events/highest-sell-through` | Cualquiera | Conciertos que más se llenan |
| `GET /tendencias/genres/trending` | Cualquiera | Géneros en tendencia |
| `POST /tendencias/admin/feed-sources` | Admin | Añadir un medio |
| `GET /tendencias/admin/feed-sources` | Admin | Los medios |
| `PUT /tendencias/admin/feed-sources/{id}/approve` | Admin | Aprobar un medio |
| `PUT /tendencias/admin/feed-sources/{id}/reject` | Admin | Rechazar un medio |
| `PUT /tendencias/admin/chronicles/{id}/hide` | Admin | Ocultar una crónica |

## Reglas

- **Nunca se guarda el artículo entero:** título, extracto de 220 caracteres como mucho, medio y enlace.
- **Una crónica oculta** no vuelve aunque siga en el feed.
- **Lo que llega de un medio no es de fiar:** solo queda texto, no se admite `DOCTYPE` y no se abren direcciones internas.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `DUPLICATE_FEED_SOURCE` | 409 | Ese medio ya está |
| `INVALID_FEED_SOURCE` | 400 | La dirección no es válida |
| `INVALID_FEED_SOURCE_TRANSITION` | 409 | El medio ya estaba en ese estado |
| `INVALID_PERIOD` | 400 | Las fechas no son válidas |
| `CHRONICLE_NOT_FOUND` | 404 | La crónica no existe |
| `FEED_SOURCE_NOT_FOUND` | 404 | El medio no existe |

## Limitaciones conocidas

- Aprobar un medio publica todo lo que traiga, sin revisar cada artículo.
- Una reseña cuenta para todo el cartel, no solo para el cabeza.
