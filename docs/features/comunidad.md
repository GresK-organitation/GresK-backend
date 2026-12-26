# Comunidad: seguir, listas, diario y creadores

Cuatro piezas que comparten una regla: qué puede ver cada uno depende de si la cuenta es privada y de a quién se sigue.

```mermaid
sequenceDiagram
    actor A as Ana
    actor B as Biel (cuenta privada)
    participant S as social
    participant J as journal
    participant C as curation
    participant M as musicdna
    A->>S: POST /users/{userId}/follow
    S-->>A: solicitud pendiente
    B->>S: POST /users/{requesterId}/follow-requests/accept
    S--)S: UserFollowedEvent (nadie lo escucha aún)
    B->>J: POST /journal/entries (pública)
    J--)M: JournalEntryCreatedEvent
    A->>J: GET /journal/following
    J->>S: SocialApi (a quién sigue)
    J-->>A: las fotos de Biel
    A->>C: POST /lists/{id}/items (la entrada de Biel)
    C->>J: JournalApi (¿la puede ver?)
    J->>S: SocialApi.canSeeActivityOf
    C-->>A: añadida
```

## Módulos

- [`social`](../../src/main/java/com/gresk/modules/social/README.md): a quién se sigue y quién ve la actividad de cada cuenta.
- [`journal`](../../src/main/java/com/gresk/modules/journal/README.md): el diario, con fotos y vídeos, y los reportes.
- [`curation`](../../src/main/java/com/gresk/modules/curation/README.md): las listas de reseñas y entradas del diario.
- [`tastemaker`](../../src/main/java/com/gresk/modules/tastemaker/README.md): los creadores y sus recomendaciones.
- [`review`](../../src/main/java/com/gresk/modules/review/README.md): las reseñas que se añaden a las listas.
- [`musicdna`](../../src/main/java/com/gresk/modules/musicdna/README.md): recalcula el ADN al escribir en el diario.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /users/search` | Con sesión | Buscar personas por nombre o ciudad |
| `POST /users/{userId}/follow` | Con sesión | Seguir a una persona |
| `DELETE /users/{userId}/follow` | Con sesión | Dejar de seguir o retirar la solicitud |
| `GET /users/{userId}/followers` | Con sesión | Quién sigue a una persona |
| `GET /users/{userId}/following` | Con sesión | A quién sigue una persona |
| `GET /users/{userId}/follow-stats` | Con sesión | Seguidores, seguidos y mi relación con una persona |
| `GET /users/me/follow-requests` | Con sesión | Solicitudes que esperan mi respuesta |
| `POST /users/{requesterId}/follow-requests/accept` | Con sesión | Aceptar una solicitud |
| `POST /users/{requesterId}/follow-requests/reject` | Con sesión | Rechazar una solicitud |
| `GET /users/me/privacy` | Con sesión | Ver si mi cuenta es privada |
| `PUT /users/me/privacy` | Con sesión | Hacer privada o pública mi cuenta |
| `POST /journal/entries` | Con sesión | Escribir una entrada |
| `POST /journal/entries/bulk` | Con sesión | Importar conciertos antiguos |
| `GET /journal/entries/mine` | Con sesión | Mi diario |
| `GET /journal/entries/{id}` | Con sesión | Leer una entrada |
| `PUT /journal/entries/{id}` | Con sesión | Corregir una entrada mía |
| `DELETE /journal/entries/{id}` | Con sesión | Borrar una entrada mía, con sus fotos y vídeos |
| `POST /journal/entries/{id}/media` | Con sesión | Añadir una foto o un vídeo |
| `DELETE /journal/entries/{id}/media/{mediaId}` | Con sesión | Quitar una foto o un vídeo |
| `GET /journal/following` | Con sesión | Fotos y vídeos de la gente a la que sigo |
| `GET /journal/events/{eventId}` | Con sesión | Fotos y vídeos de un concierto |
| `POST /journal/entries/{id}/reports` | Con sesión | Reportar una entrada |
| `GET /admin/journal-reports` | Admin | Entradas con reportes sin revisar |
| `POST /admin/journal-reports/{entryId}/remove` | Admin | Retirar la entrada |
| `POST /admin/journal-reports/{entryId}/dismiss` | Admin | Descartar los reportes |
| `POST /lists` | Con sesión | Crear una lista |
| `GET /lists/mine` | Con sesión | Mis listas |
| `GET /lists/discover` | Con sesión | Descubrir listas públicas |
| `GET /lists/{id}` | Con sesión | Leer una lista |
| `PUT /lists/{id}` | Con sesión | Cambiar el título, la descripción o quién ve una lista mía |
| `DELETE /lists/{id}` | Con sesión | Borrar una lista mía |
| `POST /lists/{id}/items` | Con sesión | Añadir una reseña o una entrada del diario |
| `PUT /lists/{id}/items/reorder` | Con sesión | Ordenar los elementos |
| `DELETE /lists/{id}/items/{itemId}` | Con sesión | Quitar un elemento |
| `POST /lists/{id}/follow` | Con sesión | Seguir una lista |
| `DELETE /lists/{id}/follow` | Con sesión | Dejar de seguir una lista |
| `POST /tastemakers` | Admin | Invitar a un creador |
| `POST /tastemakers/{id}/revoke` | Admin | Retirar el perfil de un creador |
| `GET /tastemakers/{id}` | Con sesión | El perfil de un creador |
| `POST /tastemakers/{id}/follow` | Con sesión | Seguir a un creador |
| `POST /tastemakers/recommendations` | Con sesión | Escribir una recomendación |
| `POST /tastemakers/recommendations/{id}/publish` | Con sesión | Publicar una recomendación mía |
| `POST /tastemakers/recommendations/{id}/retract` | Con sesión | Retirar una recomendación mía publicada |
| `GET /users/me/tastemaker-feed` | Con sesión | Lo último de los creadores a los que sigo |

## Reglas

- **Seguir:** una cuenta pública se sigue al momento; una privada recibe una solicitud. El perfil básico es siempre visible; las listas de seguidores y la actividad, no.
- **Diario:** hasta 10 fotos y 5 vídeos de 15 segundos por entrada. Se puede apuntar cualquier concierto, con entrada o sin ella. No cuenta en ninguna media.
- **Reportes:** quien reporta una entrada deja de verla en sus listas. Solo un administrador la retira para el resto.
- **Listas:** hasta 200 elementos, privadas o públicas. Guardan la referencia, no una copia: si algo deja de ser visible, sale como no disponible.
- **Creadores:** los invita un administrador. Una recomendación va de `DRAFT` a `PUBLISHED` y a `RETRACTED`, y no se edita. El creador declara si está patrocinada; el conflicto de interés lo calcula el servidor al publicar. Al retirar a un creador deja de verse lo que publicó.
- **Ventas de una recomendación:** la compra se le apunta solo si estaba publicada y era de ese concierto.
- **Lo que no se puede ver** responde 404, salvo las listas de seguidores de una cuenta privada, que responden 403.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `CANNOT_FOLLOW_SELF` | 400 | Intenta seguirse |
| `PRIVATE_ACCOUNT` | 403 | Pide los seguidores de una cuenta privada a la que no sigue |
| `FOLLOW_REQUEST_NOT_FOUND` | 404 | La solicitud no existe o ya se contestó |
| `JOURNAL_ENTRY_NOT_FOUND` | 404 | La entrada no existe o no la puede ver |
| `TOO_MANY_MEDIA_ITEMS` | 422 | Más de 10 fotos o 5 vídeos |
| `CURATED_LIST_NOT_FOUND` | 404 | La lista no existe o no la puede ver |
| `DUPLICATE_LIST_ITEM` | 409 | Ese elemento ya está en la lista |
| `REFERENCED_ENTRY_NOT_FOUND` | 404 | La reseña o la entrada no existe o no la puede ver |
| `DUPLICATE_TASTEMAKER` | 409 | Esa cuenta ya es creadora |
| `TASTEMAKER_FORBIDDEN` | 403 | No es creador, o la recomendación no es suya |
| `INVALID_RECOMMENDATION` | 422 | La recomendación no está completa o su estado no lo permite |

## Limitaciones conocidas

- No se puede bloquear a nadie ni echar a un seguidor.
- No hay avisos: `UserFollowedEvent` y `FollowRequestedEvent` se publican, pero nadie los escucha.
