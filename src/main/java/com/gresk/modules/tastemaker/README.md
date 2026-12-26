# Módulo tastemaker

Responsabilidad: los creadores (promotoras, sellos, periodistas, artistas locales y medios), lo que recomiendan a sus seguidores y qué
ventas traen esas recomendaciones.

## Funcionalidades

- Un administrador invita a los creadores y puede retirarles el perfil. No hay alta por cuenta propia.
- Un creador recomienda conciertos, artistas, recintos o listas, y dice si alguien le paga por ello.
- Los fans siguen a los creadores y ven sus recomendaciones en Inicio.
- Cada compra que llega desde una recomendación queda atribuida a ella.

## Modelo de dominio

- **`TastemakerProfile`** (agregado): va unido a una cuenta, una sola vez. `VERIFIED` → `REVOKED`, sin vuelta atrás.
- **`Recommendation`** (agregado): `DRAFT` → `PUBLISHED` → `RETRACTED`. No se edita.
  - `SponsorshipInfo`: si está patrocinada y por quién. Lo declara el creador.
  - Conflicto de interés: lo calcula el servidor al publicar y ya no cambia (`ConflictOfInterest`). Solo se puede saber de una promotora:
    si organiza el concierto o ha dado de alta al equipo del artista.
- `RecommendationAttribution`: la compra que trajo una recomendación. Una por entrada, como mucho.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `InviteTastemakerUseCase`, `RevokeTastemakerUseCase`, `ListTastemakersUseCase` | Administrador | Gestiona los creadores | — |
| `GetTastemakerUseCase`, `GetMyTastemakerProfileUseCase` | Fan, creador | Lee un perfil | — |
| `FollowTastemakerUseCase`, `UnfollowTastemakerUseCase` | Fan | Seguir y dejar de seguir | — |
| `ListTastemakerFollowersUseCase`, `ListFollowedTastemakersUseCase` | Fan | Quién sigue a quién | — |
| `CreateRecommendationUseCase`, `PublishRecommendationUseCase`, `RetractRecommendationUseCase` | Creador | Escribe, publica y retira | — |
| `GetRecommendationUseCase`, `ListPublishedRecommendationsUseCase`, `GetTastemakerFeedUseCase` | Fan | Lee recomendaciones | — |
| `ListOwnRecommendationsUseCase` | Creador | Todas las suyas, en cualquier estado | — |
| `AttributePurchaseUseCase` | Sistema | Atribuye una compra | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST, GET | `/api/v1/tastemakers` | ADMIN | Invitar y listar por estado |
| POST | `/api/v1/tastemakers/{id}/revoke` | ADMIN | Retirar el perfil |
| GET | `/api/v1/tastemakers/{id}`, `/api/v1/users/me/tastemaker-profile` | Con sesión | Un perfil y el mío |
| POST, DELETE | `/api/v1/tastemakers/{id}/follow` | Con sesión | Seguir y dejar de seguir |
| GET | `/api/v1/tastemakers/{id}/followers`, `/api/v1/users/me/followed-tastemakers` | Con sesión | Ids, paginados |
| POST | `/api/v1/tastemakers/recommendations` | Creador en activo | Escribir un borrador |
| POST | `/api/v1/tastemakers/recommendations/{id}/publish`, `/retract` | Su autor | Publicar y retirar |
| GET | `/api/v1/tastemakers/recommendations/{id}` | Con sesión | Leer una; sin publicar, solo su autor |
| GET | `/api/v1/tastemakers/{id}/recommendations` | Con sesión | Las publicadas, paginadas |
| GET | `/api/v1/tastemakers/{id}/recommendations/manage` | Su autor | Todas, paginadas |
| GET | `/api/v1/users/me/tastemaker-feed` | Con sesión | Lo último de quienes sigo, paginado |

Lo que es de otro creador responde 404, igual que si no existiera.

## Integración con otros módulos

- Usa `AccountApi` (que la cuenta exista), `PromoterApi` (que una promotora lo sea), `EventApi` y `ArtistTeamApi` (conflicto de interés).
- Escucha `TicketPurchasedEvent` (`ticket`), después de confirmar la compra y en segundo plano. Si llega repetido no cuenta dos veces: lo
  garantiza `uq_recommendation_attributions_ticket`.
- No ofrece `api` ni publica eventos.

## Persistencia

`tastemaker_profiles`, `tastemaker_followers`, `recommendations` y `recommendation_attributions` (V5).

## Adaptadores externos

Ninguno.

## Jobs programados

Ninguno.

## Tests

- Dominio: `TastemakerProfileTest` y `RecommendationTest`.
- Casos de uso con los puertos en memoria: `TastemakerServicesTest`. Evento: `TastemakerModuleEventListenerTest`.
- Web: `TastemakerControllerTest`.
- Integración con PostgreSQL, con la misma compra repetida a la vez: `TastemakerIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.tastemaker.**'
```

## Decisiones y limitaciones conocidas

- **La recomendación que trajo una compra la dice la app de quien compra.** Solo cuenta si estaba publicada, era de ese concierto y el creador sigue activo.
- **Al retirar un perfil deja de verse lo que publicó.** No se borra: él lo sigue encontrando en su gestión. Un administrador no puede
  retirar una recomendación suelta.
- **Al recomendar no se comprueba que lo recomendado exista.** La app solo deja elegir del catálogo.
- **Los seguidores se devuelven solo con su id**, y los puede ver cualquiera con sesión.
- **Las recomendaciones de Inicio cuentan hasta 500 creadores seguidos**, los últimos.
