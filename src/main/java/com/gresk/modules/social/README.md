# Módulo social

Responsabilidad: quién sigue a quién entre los fans y quién puede ver la actividad de cada cuenta.

## Funcionalidades

- Buscar a otras personas por nombre o ciudad.
- Seguir a una persona y dejar de seguirla.
- Hacer privada la cuenta: quien quiera seguirla tiene que pedirlo, y se acepta o se rechaza.
- Ver los seguidores y seguidos de una persona, y cuántos son.

## Modelo de dominio

- **`FollowRequest`** (agregado): solicitud para seguir una cuenta privada. Solo se contesta una vez; si se vuelve a pedir después, se
  reabre la misma.
- Seguir a alguien no tiene más datos que la pareja y la fecha: vive en `UserFollowRepository`, sin agregado.

```mermaid
stateDiagram-v2
    [*] --> PENDING: pedir
    PENDING --> ACCEPTED: aceptar
    PENDING --> REJECTED: rechazar
    PENDING --> [*]: retirar
    ACCEPTED --> PENDING: volver a pedir
    REJECTED --> PENDING: volver a pedir
```

### Quién ve qué

| Dato | Cuenta pública | Cuenta privada |
|---|---|---|
| Nombre, ciudad, avatar y contadores | Todos | Todos |
| Listas de seguidores y seguidos | Todos | Ella y sus seguidores; el resto, 403 `PRIVATE_ACCOUNT` |
| Actividad de otros módulos (diario, listas, ADN musical) | Lo que diga cada módulo | Ella y sus seguidores, con `SocialApi.canSeeActivityOf` |

La regla está en un solo sitio: `AccountVisibility`.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `RequestFollowUseCase` | Fan | Sigue o, si la cuenta es privada, lo pide | `UserFollowedEvent`, `FollowRequestedEvent` |
| `UnfollowUserUseCase` | Fan | Deja de seguir o retira la solicitud | — |
| `AcceptFollowRequestUseCase` | Dueña de la cuenta | Acepta una solicitud | `UserFollowedEvent` |
| `RejectFollowRequestUseCase` | Dueña de la cuenta | Rechaza una solicitud | — |
| `ListFollowRequestsUseCase` | Dueña de la cuenta | Solicitudes pendientes | — |
| `ListFollowersUseCase`, `ListFollowingUseCase` | Fan | Listas de una persona | — |
| `GetFollowStatsUseCase` | Fan | Contadores y relación con esa persona | — |
| `SearchUsersUseCase` | Fan | Buscador | — |
| `GetAccountPrivacyUseCase` | Fan | Dice si su cuenta es privada | — |
| `SetAccountPrivacyUseCase` | Fan | Hace privada o pública su cuenta | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/users/search` | Con sesión | Buscar personas |
| POST, DELETE | `/api/v1/users/{id}/follow` | Con sesión | Seguir y dejar de seguir |
| GET | `/api/v1/users/{id}/followers`, `/following` | Con sesión | Listas, paginadas |
| GET | `/api/v1/users/{id}/follow-stats` | Con sesión | Contadores |
| GET | `/api/v1/users/me/follow-requests` | Con sesión | Solicitudes pendientes, paginadas |
| POST | `/api/v1/users/{id}/follow-requests/accept`, `/reject` | Con sesión | Contestar |
| GET, PUT | `/api/v1/users/me/privacy` | Con sesión | Cuenta privada o pública |

## Integración con otros módulos

- Ofrece `SocialApi`: a quién sigue una persona (`review`, `journal`) y si puede ver la actividad de otra (`journal`, `curation`).
- Usa `UserApi` para los perfiles y el buscador.
- Publica `UserFollowedEvent` y `FollowRequestedEvent`. Hoy no los escucha nadie.

## Persistencia

`user_follows`, `follow_requests` y `user_privacy_settings` (V5). Sin fila en
`user_privacy_settings`, la cuenta es pública. `user_follows` no lleva versión: sus filas se crean y se borran, no cambian.

Seguir pone en fila los toques de una misma persona (`UserTurnPort`), así que dos a la vez no chocan.

## Adaptadores externos

Ninguno.

## Jobs programados

Ninguno.

## Tests

- Dominio: `FollowRequestTest`.
- Casos de uso y `api` con los puertos en memoria: `SocialServicesTest`.
- Web: `SocialControllerTest`.
- Integración con PostgreSQL, con privacidad y toques simultáneos: `SocialGraphIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.social.**'
```

## Decisiones y limitaciones conocidas

- Una cuenta privada responde 403 y no 404: que la cuenta existe es público, porque sale en el buscador.
- Al hacer privada la cuenta, quien ya la seguía la sigue viendo. No se puede echar a un seguidor ni bloquear a nadie.
- Al hacer pública la cuenta, las solicitudes pendientes se quedan como están hasta que se contestan o esa persona vuelve a pulsar
  «Seguir».
- El buscador no da el total de resultados: `UserApi` no lo ofrece y la pantalla solo enseña los primeros.
