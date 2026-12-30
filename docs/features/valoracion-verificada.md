# Valoración verificada

Quien entró al concierto lo valora. Solo cuenta quien estuvo: hace falta que la entrada se escaneara en la puerta.

```mermaid
sequenceDiagram
    actor F as Fan
    participant R as review
    participant T as ticket
    participant E as event
    participant A as artist
    participant U as user
    participant M as musicdna
    F->>R: POST /reviews (cinco notas, comentario y foto)
    R->>T: TicketApi (entrada vendida y suya)
    alt no es suya o es de otro concierto
        R-->>F: 404 REVIEW_TICKET_NOT_FOUND
    else no se escaneó
        R-->>F: 422 REVIEW_TICKET_NOT_SCANNED
    else entró
        R->>E: EventRatingApi (medias del concierto)
        R->>A: ArtistApi (nota del artista)
        R->>U: UserApi (puntos)
        R-->>F: 201
        R--)M: ReviewSubmittedEvent
    end
```

## Módulos

- [`review`](../../src/main/java/com/gresk/modules/review/README.md): la reseña, su verificación y los «me gusta».
- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): si tiene entrada y si se escaneó.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): las medias del concierto.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): la nota del artista.
- [`user`](../../src/main/java/com/gresk/modules/user/README.md): los puntos y el nombre.
- [`social`](../../src/main/java/com/gresk/modules/social/README.md): las reseñas de la gente a la que se sigue.
- [`musicdna`](../../src/main/java/com/gresk/modules/musicdna/README.md): recalcula el ADN musical.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /reviews` | Con sesión | Valorar un concierto |
| `PUT /reviews/{id}` | Con sesión | Corregir mi reseña |
| `GET /reviews/users/me` | Con sesión | Mis reseñas |
| `GET /reviews/events/{eventId}` | Con sesión | Reseñas de un evento |
| `GET /reviews/events/{eventId}/stats` | Con sesión | Medias de un evento |
| `GET /reviews/following` | Con sesión | Reseñas de la gente a la que sigo |
| `POST /reviews/{id}/likes` | Con sesión | Me gusta una reseña |
| `DELETE /reviews/{id}/likes` | Con sesión | Ya no me gusta una reseña |
| `GET /users/me/events` | Con sesión | Los conciertos a los que he ido |

## Reglas

- **Solo valora quien entró:** hace falta la entrada escaneada en la puerta. No hay plazo.
- **Notas de 1 a 5** para artista, sonido, ambiente, sala y setlist. La global es la media redondeada.
- **Una por entrada.** Se puede corregir, pero la verificación y los puntos no cambian.
- **Puntos:** 50, más 25 con comentario y 20 con foto.
- **En las medias del concierto y del artista** solo cuentan las verificadas. La nota vale para todo el cartel.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `REVIEW_TICKET_NOT_FOUND` | 404 | La entrada no existe, no es suya, no está pagada o es de otro concierto |
| `REVIEW_TICKET_NOT_SCANNED` | 422 | Tiene entrada, pero no se escaneó en la puerta |
| `REVIEW_ALREADY_EXISTS` | 409 | Esa entrada ya tiene reseña |
| `INVALID_RATING` | 422 | Una nota fuera de 1 a 5 |
| `REVIEW_ALREADY_LIKED` | 409 | Ya le había dado «me gusta» |
| `REVIEW_NOT_FOUND` | 404 | La reseña no existe o no es suya |

## Limitaciones conocidas

- Las reseñas antiguas de quien no entró siguen publicadas, sin contar en las medias.
- No hay moderación de reseñas.
