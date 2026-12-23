# Módulo journal

Responsabilidad: el diario musical de cada fan, con sus fotos y vídeos, y lo que de él ve la gente que le sigue.

## Funcionalidades

- Apuntar cualquier concierto, con o sin entrada comprada y aunque la fecha se recuerde a medias, e importar de golpe los antiguos.
- Valorarlo con criterios propios; la app sugiere algunos según el género.
- Añadir fotos y vídeos cortos.
- Ver en Inicio y en la ficha de un concierto las fotos de la gente a la que se sigue.
- Reportar una entrada ajena; un administrador la retira o descarta los reportes.

## Modelo de dominio

- **`JournalEntry`** (agregado): de quién es, cómo se escribió, su contenido y sus fotos y vídeos.
  - `JournalEntryContent`: lo que se puede corregir. Obligatorios: artista (texto libre o del catálogo), fecha y visibilidad.
  - `ApproxDate`: fecha no futura y con qué precisión se recuerda (día, mes o año).
  - `RatingCriterion`: nombre libre y nota del 1 al 5. Hasta 10 por entrada.
  - `JournalMedia`: hasta 10 fotos y 5 vídeos de 15 segundos.
- `PendingJournalReport`: una entrada con reportes sin revisar.

No es una reseña: nunca cuenta en las medias de eventos ni de artistas.

### Quién ve una entrada

| Entrada | Quién la ve |
|---|---|
| Privada | Su autor |
| Pública de una cuenta pública | Cualquiera con sesión que tenga su dirección; en las listas, solo quien sigue al autor |
| Pública de una cuenta privada | Su autor y sus seguidores |
| Retirada por un administrador | Su autor |

Una entrada que no se puede ver responde 404, igual que si no existiera. La regla está en `JournalAccess`.

### Qué pasa al reportar

| Situación | Resultado |
|---|---|
| Una persona la reporta | Deja de salirle **a ella** en las listas. Repetirlo no cuenta dos veces |
| La reportan varias | **No se oculta sola**, sean cuantas sean: el resto la sigue viendo y al administrador le sale cuántas van |
| El administrador la retira | Solo la ve su autor, aunque la corrija o la vuelva a publicar |
| El administrador descarta los reportes | Se sigue viendo, menos en las listas de quien la reportó. Un reporte nuevo de otra persona la devuelve a la bandeja |

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateJournalEntryUseCase` | Fan | Escribe una entrada | `JournalEntryCreatedEvent` |
| `ImportJournalEntriesUseCase` | Fan | Escribe hasta 100; las que fallan no arrastran al resto | `JournalEntryCreatedEvent` por cada una |
| `UpdateJournalEntryUseCase`, `DeleteJournalEntryUseCase` | Autor | Corrige o borra | — |
| `AddJournalMediaUseCase`, `RemoveJournalMediaUseCase` | Autor | Fotos y vídeos | — |
| `GetJournalEntryUseCase`, `ListMyJournalEntriesUseCase` | Fan | Lee una entrada o su diario | — |
| `GetSuggestedRatingCriteriaUseCase` | Fan | Criterios sugeridos por género | — |
| `ListFollowingJournalUseCase`, `ListEventJournalUseCase` | Fan | Fotos de su gente | — |
| `ReportJournalEntryUseCase` | Fan | Reporta una entrada ajena | — |
| `ListJournalReportsUseCase`, `ResolveJournalReportsUseCase` | Administrador | Revisa los reportes | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/journal/entries`, `/entries/bulk` | Con sesión | Escribir una o importar varias |
| GET, PUT, DELETE | `/api/v1/journal/entries/{id}` | Con sesión | Leer, corregir y borrar |
| GET | `/api/v1/journal/entries/mine` | Con sesión | Mi diario, paginado y con filtros |
| POST | `/api/v1/journal/entries/{id}/media` | Con sesión | Subir una foto o un vídeo |
| DELETE | `/api/v1/journal/entries/{id}/media/{mediaId}` | Con sesión | Quitarlos |
| GET | `/api/v1/journal/rating-templates` | Con sesión | Criterios sugeridos |
| GET | `/api/v1/journal/following` | Con sesión | Fotos de mi gente: 30 días, 100 como mucho |
| GET | `/api/v1/journal/events/{eventId}` | Con sesión | Fotos de un concierto: 50 como mucho |
| POST | `/api/v1/journal/entries/{id}/reports` | Con sesión | Reportar |
| GET | `/api/v1/admin/journal-reports` | ADMIN | Reportes sin revisar, paginados |
| POST | `/api/v1/admin/journal-reports/{entryId}/remove`, `/dismiss` | ADMIN | Retirar o descartar |

## Integración con otros módulos

- Ofrece `JournalApi`: si una persona puede ver una entrada (`curation`).
- Usa `SocialApi` (a quién se sigue y qué cuentas se pueden ver), `UserApi` (nombres), `ArtistApi` y `EventApi` (que existan los que
  se enlazan).
- Publica `JournalEntryCreatedEvent`, que escucha `musicdna`. No escucha ninguno.

## Persistencia

`journal_entries` y `journal_entry_media` (V13) y `journal_entry_reports` (V85). Versión e índices de las listas: V105. Las fotos y
los vídeos no llevan versión: se añaden y se quitan, no cambian. `uq_journal_report_per_user` garantiza un reporte por persona.

`musicdna` y `discovery` leen `journal_entries` con SQL de solo lectura.

## Adaptadores externos

Cloudinary, a través de `ImageStoragePort` y `VideoStoragePort` (`shared`). El contenido del fichero tiene que ser de verdad una
imagen o un vídeo; si no, 422 y no se sube nada.

- Se sube antes de abrir la transacción. Si la entrada no se puede guardar, el fichero se borra.
- Al quitar una foto o borrar la entrada, primero se guarda el cambio y después se borra el fichero. Si Cloudinary falla ahí, el fichero
  queda suelto y se anota en el log.

## Jobs programados

Ninguno.

## Tests

- Dominio: `JournalEntryTest`, `JournalMediaTest`, `RatingCriterionTest` y `ApproxDateTest`.
- Casos de uso y `api` con los puertos en memoria: `JournalServicesTest`.
- Web: `JournalControllerTest`.
- Integración con PostgreSQL y un Cloudinary simulado: `JournalDiaryIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.journal.**'
```

## Decisiones y limitaciones conocidas

- **Una entrada pública se puede leer con su dirección sin seguir al autor.** En las listas no sale, que es lo que la app promete al
  subir fotos.
- **No hay retirada automática** por número de reportes ni se avisa al autor de que se ha retirado su entrada.
- **Las listas de fotos cuentan hasta 500 personas seguidas**, las últimas.
