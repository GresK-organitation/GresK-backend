# Módulo rider

Responsabilidad: lo que cada artista necesita para tocar, en técnica y en hospitalidad, y qué falta por confirmar en cada concierto.

## Funcionalidades

Para la promotora:

- Escribir un rider en blanco, desde una plantilla (banda de rock, DJ, dúo acústico) o copiando otro.
- Decir quién pone cada cosa, proponer alternativas y aprobarlas o rechazarlas.
- Darlo por listo, archivarlo y recuperarlo.
- Descargarlo en PDF, enviarlo por correo y compartirlo con un enlace de solo lectura que caduca y se puede revocar.
- Vincularlo a un concierto y confirmar punto a punto lo que pide. Si el rider cambia después, el checklist dice qué ha cambiado y se
  pone al día sin perder lo confirmado.
- Recibir un aviso a menos de 72 horas del concierto si falta algo obligatorio.

Para quien recibe el enlace (la sala, el equipo técnico): leer el rider sin cuenta.

## Modelo de dominio

- **`Rider`** (agregado): de un artista y una promotora. Es un borrador hasta que se da por listo.
  - `RiderSheet`: los datos generales. Prueba de sonido, equipo, medidas y plano del escenario, y notas.
  - `RiderLineItem`: algo que se pide (`LineItemRequest`), quién lo pone y la alternativa propuesta (`EquipmentEquivalence`).
- **`EventRiderChecklist`** (agregado): lo que hay que confirmar para un concierto. Copia lo que pide el rider al vincularlo.
- **`RiderAlert`** (agregado): el aviso de que faltan cosas.
- `RiderItemCategory` separa lo técnico de la hospitalidad. `OTHER` va con lo técnico, pero no obliga a dar las medidas del escenario.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateRiderUseCase`, `CloneRiderUseCase` | Promotora | Rider nuevo, de plantilla o copiado | — |
| `ListRidersUseCase`, `GetRiderUseCase` | Promotora | Sus riders | — |
| `UpdateRiderUseCase` | Promotora | Cambia los datos generales | — |
| `PublishRiderUseCase`, `ArchiveRiderUseCase` | Promotora | Lo da por listo; lo archiva o recupera | — |
| `AddLineItemUseCase`, `UpdateLineItemUseCase`, `RemoveLineItemUseCase` | Promotora | Ítems | — |
| `SetLineItemFulfillmentUseCase` | Promotora | Dice quién pone un ítem | — |
| `ProposeSubstitutionUseCase`, `DecideSubstitutionUseCase` | Promotora | Alternativas | — |
| `GenerateRiderPdfUseCase`, `SendRiderByEmailUseCase` | Promotora | PDF y correo | — |
| `ShareRiderUseCase` | Promotora | Crea, consulta y revoca el enlace | — |
| `GetPublicRiderUseCase` | Cualquiera con el enlace | Lee el rider y cuenta la visita | — |
| `LinkRiderToEventUseCase`, `UpdateChecklistUseCase` | Promotora | Crea el checklist; lo pone al día o cambia de rider | — |
| `GetEventChecklistUseCase`, `ToggleChecklistEntryUseCase` | Promotora | Consulta y confirma | — |
| `GetPendingRidersUseCase` | Promotora | Conciertos de los próximos 30 días con algo sin confirmar | — |
| `GetRiderAlertsUseCase`, `MarkRiderAlertReadUseCase` | Promotora | Avisos | — |
| `SendRiderAlertsUseCase` | Job | Crea los avisos | — |

## API REST

Todas las rutas son para el rol `PROMOTER`, salvo la pública. Lo de otra promotora responde 404.

| Método | Ruta | Descripción |
|---|---|---|
| POST, GET | `/api/v1/riders` | Crear en blanco; listado paginado |
| POST | `/api/v1/riders/from-template` | Crear desde una plantilla |
| GET, PUT | `/api/v1/riders/{riderId}` | Ver; cambiar los datos generales |
| POST | `/api/v1/riders/{riderId}/{publish, clone, archive, restore}` | Dar por listo, copiar, archivar, recuperar |
| POST | `/api/v1/riders/{riderId}/line-items` | Añadir un ítem |
| PUT, DELETE | `/api/v1/riders/{riderId}/line-items/{lineItemId}` | Cambiarlo; quitarlo |
| POST | `/api/v1/riders/{riderId}/line-items/{lineItemId}/{fulfillment, substitution, substitution/decision}` | Quién lo pone y alternativas |
| GET | `/api/v1/riders/{riderId}/pdf` | PDF |
| POST | `/api/v1/riders/{riderId}/email` | Enviarlo desde el Gmail de la promotora |
| GET, POST, DELETE | `/api/v1/riders/{riderId}/share-link` | Enlace público |
| GET | `/api/v1/riders/{riderId}/public/{token}` | **Pública.** Leer el rider compartido |
| GET | `/api/v1/artists/{artistId}/riders` | Riders de un artista, paginado |
| POST | `/api/v1/events/{eventId}/rider` | Vincular un rider al concierto |
| GET, PUT | `/api/v1/events/{eventId}/checklist` | Checklist; ponerlo al día o cambiar de rider |
| PATCH | `/api/v1/events/{eventId}/checklist/{entryId}/confirm` | Confirmar un punto, o deshacerlo |
| GET | `/api/v1/promoter/pending-riders` | Conciertos con cosas sin confirmar |
| GET | `/api/v1/promoter/rider-alerts` | Avisos sin leer, paginado |
| PATCH | `/api/v1/promoter/rider-alerts/{alertId}/read` | Marcar como leído |

## Integración con otros módulos

- **Ofrece** `RiderApi`: saber si un rider es de una promotora (`contract`) y el último publicado de un artista (`quotation`)
  y cuánto falta por confirmar para un evento (`overview`).
- **Usa** `ArtistApi` y `EventApi` para comprobar de quién son y `PromoterMailboxApi` (`email`) para enviar el correo.
- **Necesita** `PromoterLogoProvider`, el logo del PDF. Lo declara aquí y lo implementa `contract`, que ya usa este módulo.
- Los enlaces son los de `shared.domain.share`, los mismos que usan los contratos.
- No publica ni escucha eventos.

## Persistencia

`technical_riders`, `technical_rider_line_items`, `rider_staff`, `event_rider_checklists`, `checklist_entries` y `rider_alerts`.
El nombre `technical_*` es anterior a que un rider reuniera técnica y hospitalidad (V80). Los tres agregados tienen `version` y sus
filas hijas guardan el orden (V113). El plano del escenario y los atributos de cada ítem son JSON.

Las tablas `hospitality_*` que V80 dejó como respaldo no las usa ningún código.

## Adaptadores externos

`RiderPdfRenderer` (OpenPDF). `RiderPdfTexts` tiene los textos y `RiderPdfLayout`, las tipografías, los márgenes y las tablas.

## Jobs programados

`RiderAlertScheduler`, cada hora: avisa de los conciertos a menos de 72 horas con algo obligatorio sin confirmar. Uno por checklist,
cada uno en su transacción, así que repetirlo no duplica avisos y un fallo no para a los demás.

## Tests

- Dominio y casos de uso con los puertos en memoria: `RiderTest`, `EventRiderChecklistTest`, `RiderServicesTest`, `ChecklistServicesTest`.
- Web y PDF: `RiderControllersTest`, `RiderPdfRendererTest`.
- Integración con PostgreSQL: `RiderLifecycleIT` y, junto a los contratos, `ContractRiderAccessIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.rider.**'
```

## Decisiones y limitaciones conocidas

- **Un rider listo se puede seguir editando.** Los checklists no cambian solos: enseñan las diferencias y la promotora decide.
- **El aviso es uno por concierto**, aunque después se añadan más cosas al rider.
- **Un borrador también se puede compartir**, y la página pública dice que lo es.
- **Las alternativas las decide la promotora** en nombre de ambas partes: el artista no tiene acceso para aprobarlas.
- **El correo se envía fuera de la transacción.** Si falla, el enlace que se haya creado queda activo, aunque nadie lo haya recibido.
