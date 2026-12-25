# ADN musical y tarjeta compartible

Seis notas que resumen cómo vive cada persona la música en directo, y una tarjeta para compartirlo fuera de la app sin decir de quién es.

```mermaid
sequenceDiagram
    actor F as Fan
    actor X as Quien recibe el enlace
    participant R as review o journal
    participant M as musicdna
    participant DB as PostgreSQL
    participant IMG as Cloudinary
    R--)M: ReviewSubmittedEvent o JournalEntryCreatedEvent
    M->>DB: ¿falta el ADN o tiene más de 30 días?
    M->>DB: señales, seis notas e histórico
    F->>M: GET /users/me/music-dna
    M-->>F: las seis dimensiones
    F->>M: POST /users/me/music-dna/card
    alt menos de 3 conciertos
        M-->>F: 409 MUSIC_DNA_NOT_SHAREABLE
    else suficientes
        M->>M: dibuja la imagen
        M->>IMG: la sube, fuera de la transacción
        M->>DB: tarjeta con su enlace
        M-->>F: imagen y enlace
    end
    X->>M: GET /music-dna/cards/{shareToken}
    M-->>X: la tarjeta, sin nombre
```

## Módulos

- [`musicdna`](../../src/main/java/com/gresk/modules/musicdna/README.md): el cálculo, el histórico, la tarjeta y la media del público.
- [`review`](../../src/main/java/com/gresk/modules/review/README.md): las reseñas, que son parte de las señales.
- [`journal`](../../src/main/java/com/gresk/modules/journal/README.md): las entradas del diario, que son la otra parte.
- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): quién entró en un concierto.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): de quién es el concierto.
- [`user`](../../src/main/java/com/gresk/modules/user/README.md): desde cuándo está en GresK.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /users/me/music-dna` | Con sesión | Mi ADN musical |
| `GET /users/me/music-dna/history` | Con sesión | Cómo ha ido cambiando mi ADN musical |
| `GET /users/{userId}/music-dna` | Con sesión | El ADN musical de otra persona |
| `POST /users/me/music-dna/card` | Con sesión | Genera mi carta, o devuelve la que ya hay si el ADN no ha cambiado |
| `GET /music-dna/cards/{shareToken}` | Cualquiera | Una carta compartida, sin iniciar sesión |
| `POST /music-dna/cards/{shareToken}/shares` | Cualquiera | Apunta que se ha compartido una carta, sin iniciar sesión |
| `GET /events/{eventId}/music-dna-insights` | Promotora | El ADN musical medio de quienes entraron en un concierto propio |

## Reglas

- **Dimensiones:** intensidad, diversidad, criticidad, localismo, antigüedad y autenticidad.
- **Cuándo se calcula:** al publicar una reseña o una entrada del diario, si no hay ADN o tiene más de 30 días, y todos los domingos a las 4:00.
- **La tarjeta** es de un cálculo concreto y no cambia. Si ya hay una para el ADN actual, se devuelve la misma.
- **Para la promotora**, la media de quienes entraron en su concierto, solo a partir de 5 personas (`MUSICDNA_B2B_MIN_SAMPLE_SIZE`).

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `MUSIC_DNA_NOT_SHAREABLE` | 409 | Tiene menos de 3 conciertos documentados |
| `MUSIC_DNA_NOT_FOUND` | 404 | Todavía no tiene ADN |
| `MUSIC_DNA_NOT_FOUND` | 404 | El enlace no existe |

## Limitaciones conocidas

- Una tarjeta ya compartida se sigue viendo con su enlace aunque la cuenta pase a ser privada.
