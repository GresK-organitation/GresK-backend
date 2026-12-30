# Módulo user

Responsabilidad: el perfil de cada fan (quién es, qué le gusta, cuántos puntos lleva) y lo que se le recomienda por ello.

## Funcionalidades

Para el fan:

- Ver su inicio, con su perfil, hasta tres conciertos y hasta tres canciones que le pueden gustar.
- Editar su nombre, su descripción, su ciudad y sus géneros, y cambiar su foto.
- Ganar puntos al valorar conciertos. Con 500 pasa del nivel `FREE` al `PREMIUM`.

## Modelo de dominio

- **`User`** (agregado): comparte id con su cuenta. Los puntos solo se suman; al llegar a 500 sube de nivel y no baja.
- **`EventRecommendation`** y **`MusicRecommendation`**: lo que se recomienda. No se guardan.
- **`GreskArtist`**: un artista de GresK que está en Spotify. Decide el motivo por el que se recomienda, del más fuerte al
  más débil: toca esta semana en la ciudad del fan, ha sacado disco en los últimos 7 días, ha ganado 5 puntos o más de
  popularidad, o es nuevo para el fan.

La música se elige por niveles (`MusicRecommender`) y solo baja al siguiente si faltan canciones:

```mermaid
flowchart LR
    A[Artistas de GresK de sus géneros,<br/>sin repetir los de las últimas 24 h] --> B[Canciones recientes y poco conocidas<br/>de sus géneros, primero de su ciudad]
    B --> C[Escena local y emergente<br/>de cualquier género]
```

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `RegisterUserUseCase` | Registro | Crea el perfil de una cuenta nueva | — |
| `GetUserDashboardUseCase` | Fan | Su perfil y sus recomendaciones | — |
| `UpdateUserProfileUseCase` | Fan | Edita su perfil | — |
| `UpdateUserAvatarUseCase` | Fan | Cambia su foto | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/users/me/dashboard` | USER | Mi inicio |
| PUT | `/api/v1/users/me` | USER | Editar mi perfil |
| PATCH | `/api/v1/users/me/avatar` | USER | Cambiar mi foto |

`GET /api/v1/users/me/events` (los conciertos a los que he ido) está en el módulo `review`, que es quien sabe cuáles
están valorados.

## Integración con otros módulos

- **Ofrece** `UserApi`: perfil resumido (nombre, ciudad, foto, géneros y fecha de alta), búsqueda, existencia y suma de
  puntos. La usan `discovery`, `musicdna`, `review` y `social`.
- **Usa** `EventCatalogApi` (próximos conciertos) de `event` y `ArtistCatalogApi` (artistas en Spotify) de `artist`.
- **Escucha** `UserRegisteredEvent` de `account`, síncrono y en la misma transacción:
  [`docs/domain-events.md`](../../../../../../../docs/domain-events.md).

## Persistencia

`users`, `user_genres` y `user_roles` (V2). `users` tiene `version`: si dos cambios coinciden, el segundo recibe un 409.

## Adaptadores externos

- **Spotify**, para la música. Si no responde o el circuit breaker está abierto, el inicio sale igual con `music` vacía.
  Variables: `SPOTIFY_CLIENT_ID` y `SPOTIFY_CLIENT_SECRET`.
- **Cloudinary**, para la foto. Si falla, responde 502 y el perfil no cambia.

Los artistas ya enseñados se recuerdan un día, en memoria. Los artistas de cada género y ciudad, una hora.

## Jobs programados

No tiene.

## Tests

- Dominio y casos de uso con los puertos en memoria: `UserTest`, `GreskArtistTest`, `MusicRecommenderTest`,
  `UserServicesTest`.
- Web: `UserControllerTest`.
- Integración con PostgreSQL y Spotify simulado: `UserProfileIT`, `UserRecommendationSourcesIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.user.**'
```

## Decisiones y limitaciones conocidas

- **El inicio no abre una transacción.** Puede tardar lo que tarde Spotify, y retener una conexión mientras tanto dejaría
  sin base de datos al resto. Cada consulta usa la suya.
- **Las horas son las de Madrid**, donde están las salas. Cuando haya salas en otra zona horaria, tendrá que venir del
  recinto.
- **La foto anterior no se borra** de Cloudinary al cambiarla.
- **La búsqueda de perfiles usa `LIKE '%texto%'`**, que recorre la tabla entera. Vale para el tamaño actual; con decenas
  de miles de fans hará falta un índice de trigramas.
- **La ciudad es texto libre**, sin catálogo: «Barcelona» y «BCN» son dos ciudades.
