# Módulo review

Responsabilidad: las valoraciones de los conciertos y la confianza que merece cada una.

## Funcionalidades

- Valorar un concierto con cinco notas (artista, sonido, ambiente, sala y setlist) y, si se quiere, comentario, foto y hasta cinco
  atributos libres.
- Corregir la propia reseña.
- Dar y quitar «me gusta» a la de otra persona.
- Leer las reseñas de un evento, las propias y las de la gente a la que se sigue.
- Ver los conciertos a los que se ha ido y cuáles quedan por valorar.

## Modelo de dominio

- **`Review`** (agregado): de quién es, con qué entrada, si está verificada, los puntos que dio y su contenido.
  - `ReviewContent`: lo que se puede corregir: `DetailedRating`, `ReviewComment`, foto y `ReviewCustomAttributes`.
  - `Rating`: de 1 a 5. La nota global es la media redondeada de las cinco.
  - `AttendanceVerification`: `TICKET_VERIFIED`, la entrada se escaneó en la puerta. `UNVERIFIED` solo queda en reseñas antiguas.
- `ReviewRatings`: medias de un grupo de reseñas.

### Reglas

| Regla | Qué hace el código |
|---|---|
| Quién puede valorar | Quien **entró**: su entrada de ese evento se escaneó en la puerta |
| Cuántas veces | Una por entrada, y solo se puede tener una entrada por evento |
| Qué cuenta en las medias del evento y del artista | Solo las verificadas. Una nota vale para todo el cartel |
| Plazo | No hay |
| Puntos | 50, más 25 con comentario y 20 con foto. Corregirla no los cambia |

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `SubmitReviewUseCase` | Fan que entró | Publica la reseña, suma puntos y actualiza las medias | `ReviewSubmittedEvent` |
| `UpdateReviewUseCase` | Autor | Cambia el contenido y rehace las medias | — |
| `AddReviewLikeUseCase`, `RemoveReviewLikeUseCase` | Persona con sesión | «Me gusta» | — |
| `GetEventReviewsUseCase`, `GetUserReviewsUseCase`, `GetFollowingReviewsUseCase` | Persona con sesión | Listas | — |
| `GetEventRatingStatsUseCase` | Persona con sesión | Medias de un evento | — |
| `GetAttendedEventsUseCase` | Persona con sesión | Sus conciertos, con su reseña o por valorar | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/reviews` | Con sesión | Valorar |
| PUT | `/api/v1/reviews/{id}` | Con sesión | Corregir la mía |
| POST, DELETE | `/api/v1/reviews/{id}/likes` | Con sesión | «Me gusta» |
| GET | `/api/v1/reviews/users/me` | Con sesión | Las mías, paginadas |
| GET | `/api/v1/reviews/events/{eventId}` | Con sesión | Las de un evento, paginadas |
| GET | `/api/v1/reviews/events/{eventId}/stats` | Con sesión | Medias del evento |
| GET | `/api/v1/reviews/following` | Con sesión | Las de quien sigo, paginadas |
| GET | `/api/v1/users/me/events` | Con sesión | Conciertos a los que he ido, paginados |

Una reseña o una entrada ajenas responden 404, igual que si no existieran.

## Integración con otros módulos

- Ofrece `ReviewApi`: medias de un artista y de sus conciertos (`discovery`) y si una reseña existe (`curation`).
- Usa `TicketApi` (entradas vendidas), `EventApi` y `EventRatingApi` (evento y sus medias), `ArtistApi` (nota del artista),
  `UserApi` (nombres y puntos) y `SocialApi` (a quién se sigue).
- Publica `ReviewSubmittedEvent`, que escucha `musicdna`: ver
  [`docs/domain-events.md`](../../../../../../../docs/domain-events.md). No escucha ninguno.

## Persistencia

`reviews` y `review_likes` (V4). `uq_reviews_ticket` garantiza una reseña por entrada aunque se envíe dos veces a la vez.

- La media del evento se actualiza sumando o corrigiendo una nota, con el evento bloqueado. La del artista se recalcula entera, con
  el artista bloqueado. Las dos aguantan valoraciones simultáneas.
- Los «me gusta» se insertan y se borran sin leer ni guardar la reseña: no chocan entre sí.

## Adaptadores externos

Ninguno.

## Jobs programados

Ninguno.

## Tests

- Dominio: `ReviewTest`.
- Casos de uso y `api` con los puertos en memoria: `ReviewServicesTest`.
- Web: `ReviewControllerTest`.
- Integración con PostgreSQL, con valoraciones y «me gusta» a la vez: `ReviewLifecycleIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.review.**'
```

## Decisiones y limitaciones conocidas

- **Las reseñas antiguas sin verificar siguen publicadas**, pero no cuentan en ninguna media (V14 recalculó las guardadas).
- **No hay moderación**: una reseña se puede ocultar en el dominio, pero ningún caso de uso lo hace.
- **La foto es una dirección web** que escribe quien valora; no se sube al almacén de imágenes.
