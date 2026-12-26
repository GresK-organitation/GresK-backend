# Módulo musicdna

Responsabilidad: resumir en seis dimensiones cómo vive cada persona la música en directo, a partir de lo que documenta.

## Funcionalidades

- Ver el ADN musical propio, el de otra persona y cómo ha ido cambiando.
- Compartirlo fuera de la app con una carta: una imagen y un enlace que no dicen de quién es.
- A la promotora, el ADN medio de quienes entraron en su concierto.

## Modelo de dominio

- **`UserMusicDna`**: una foto con las seis notas. Cada cálculo sustituye a la anterior y se guarda también en el histórico.
  - `MusicDnaDimension`: intensidad, diversidad, criticidad, localismo, antigüedad y autenticidad, con sus etiquetas.
  - `MusicDnaSignals` y `MusicDnaFormulas`: lo que ha documentado la persona y cómo se convierte en notas.
  - `DnaDataSufficiency`: con menos de 3 conciertos el ADN no la representa y no se puede compartir.
- **`MusicDnaCard`**: la carta de un cálculo concreto. No cambia nunca.
- **`AudienceDnaInsight`**: las medias de un público. Con muy poca gente va vacío, para que no se deduzca el de nadie.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `GetMyMusicDnaUseCase` | Fan | El suyo. Si tiene más de 30 días, lo pone al día en segundo plano | — |
| `GetUserMusicDnaUseCase` | Persona con sesión | El de otra persona | — |
| `GetMyMusicDnaHistoryUseCase` | Fan | Sus últimos cálculos | — |
| `GenerateMusicDnaCardUseCase` | Fan | Su carta; la misma mientras el ADN no cambie | — |
| `GetSharedMusicDnaCardUseCase` | Cualquiera | La carta de un enlace | — |
| `RecordMusicDnaCardShareUseCase` | Cualquiera | Apunta que se ha compartido | — |
| `GetEventAudienceDnaUseCase` | Promotora del evento | El ADN medio de su público | — |
| `RefreshUserMusicDnaUseCase` | Sistema | Lo calcula si falta o tiene más de 30 días | — |
| `CalculateUserMusicDnaUseCase` | Sistema | Lo calcula siempre | — |
| `RecalculateActiveUsersMusicDnaUseCase` | Sistema | Recalcula el de quien ha documentado algo en 7 días | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/users/me/music-dna` | Con sesión | El mío; 204 si no está calculado |
| GET | `/api/v1/users/{userId}/music-dna` | Con sesión | El de otra persona |
| GET | `/api/v1/users/me/music-dna/history` | Con sesión | Los últimos `limit`: 12 por defecto y 52 como mucho |
| POST | `/api/v1/users/me/music-dna/card` | Con sesión | Generar mi carta |
| GET | `/api/v1/music-dna/cards/{shareToken}` | Público | Una carta compartida |
| POST | `/api/v1/music-dna/cards/{shareToken}/shares` | Público, 30 por minuto e IP | Apuntar que se ha compartido |
| GET | `/api/v1/events/{eventId}/music-dna-insights` | PROMOTER | El público de mi concierto |

Errores propios: 404 `MUSIC_DNA_NOT_FOUND` y 409 `MUSIC_DNA_NOT_SHAREABLE`.

## Integración con otros módulos

- Escucha `ReviewSubmittedEvent` y `JournalEntryCreatedEvent` después del commit y en segundo plano.
- Usa `UserApi` (fecha de alta), `EventApi` (de quién es el concierto) y `TicketApi` (quién entró).
- Cuenta por SQL en las tablas de `review`, `event`, `journal` y `user`, solo lectura: por `api` habría que traerse todo lo que
  ha escrito cada persona.
- No publica eventos ni ofrece `api`: ningún módulo lo necesita.

## Persistencia

`user_music_dna`, `user_music_dna_history`, `music_dna_card` y `music_dna_card_share_event` (V6).

- Los cálculos de una misma persona van en fila (`UserTurnPort`): dos reseñas seguidas no lo calculan dos veces.
- Solo `user_music_dna` lleva `version`: en las otras tres tablas solo se añaden filas.
- Una carta compartida cuenta una vez por canal y día, con una restricción única.

## Adaptadores externos

- **Cloudinary** (`ImageStoragePort` compartido): la imagen de la carta. Se sube fuera de la transacción y se borra si la carta
  no se puede guardar.
- **Java2D** (`AwtMusicDnaCardRendererAdapter`): la dibuja. Necesita alguna fuente instalada; la imagen Docker trae DejaVu.

## Jobs programados

`music-dna-recalculate`, los domingos a las 4:00 (Madrid), con ShedLock. Sigue aunque una persona falle.

## Tests

- Dominio: `UserMusicDnaTest`, `MusicDnaFormulasTest`, `DimensionScoreTest`, `DimensionThresholdsTest`, `DnaDataSufficiencyTest`,
  `AudienceDnaInsightTest` y `MusicDnaCardTest`.
- Casos de uso con los puertos en memoria: `MusicDnaServicesTest`, `MusicDnaCardServicesTest` y `GetEventAudienceDnaServiceTest`.
- Web: `MusicDnaControllersTest`. Imagen: `AwtMusicDnaCardRendererAdapterTest`.
- Integración con PostgreSQL: `MusicDnaIT` y `MusicDnaSignalsIT`. El límite por IP: `HttpHardeningIT`, en `shared`.

```bash
./mvnw test -Dtest='com.gresk.modules.musicdna.**'
```

## Decisiones y limitaciones conocidas

- **El ADN de una cuenta privada** solo lo ve quien la sigue. A los demás se les responde 404, como si no estuviera calculado.
- **El mínimo de asistentes** para dar medias es `gresk.musicdna.b2b-min-sample-size`, 5 por defecto.
- **Las cartas generadas antes del 2026-12-23** conservan su imagen con el id de la persona en la dirección. Se sustituyen al generar otra.
- **De lo importado en bloque al diario** solo se creen los últimos cinco años.
