# Módulo show

Responsabilidad: el expediente interno de cada concierto de una promotora, de la idea a la liquidación.

## Funcionalidades

Para la promotora:

- Crear una producción con lo que sepa y completarla después: fecha, recinto y aforo.
- Simular si le salen las cuentas: cuántas entradas cubren los costes y cuánto quedaría.
- Poner el recinto en opción, confirmarlo, abrir la venta, marcar el día del concierto y liquidar.
- Preparar la ficha de venta que verá el público antes de publicarla.
- Duplicar una producción que se repite.
- Llevar una bitácora de lo que se habla y se decide.

## Modelo de dominio

- **`Show`** (agregado): datos, recinto, opción, simulación, estado y liquidación.
  - `VenueBooking`: copia del recinto y del aforo elegidos. Si después cambia la ficha de la sala, la producción no cambia.
  - `HoldWindow`: desde cuándo y hasta cuándo está el recinto en opción.
  - `FinancialSimulation`: costes (`CostLineItem`) e ingresos previstos (`RevenueAssumptions`).
  - `SettlementSummary`: el resultado real, con importes de dos decimales.
- **`ShowLogEntry`**: una anotación de la bitácora. No se edita ni se borra. Va aparte del agregado para no cargarla siempre.

```mermaid
stateDiagram-v2
    [*] --> BORRADOR
    BORRADOR --> OPCION_HOLD: con recinto
    OPCION_HOLD --> BORRADOR: caduca y pierde el recinto
    BORRADOR --> CONFIRMADO
    OPCION_HOLD --> CONFIRMADO: con fecha y recinto verificado
    CONFIRMADO --> EN_VENTA: con simulación y ficha de venta
    EN_VENTA --> EN_EJECUCION
    EN_EJECUCION --> FINALIZADO
    FINALIZADO --> LIQUIDADO
    BORRADOR --> CANCELADO
    OPCION_HOLD --> CANCELADO
    CONFIRMADO --> CANCELADO
    EN_VENTA --> CANCELADO
```

Los datos, el recinto y la simulación se editan en `BORRADOR` y `OPCION_HOLD`; la ficha de venta, también en `CONFIRMADO`.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateShowUseCase` | Promotora | Crea un borrador | — |
| `DuplicateShowUseCase` | Promotora | Copia recinto, simulación y ficha de venta a un borrador | — |
| `ListShowsUseCase`, `GetShowUseCase` | Promotora | Sus producciones | — |
| `UpdateShowDetailsUseCase` | Promotora | Cambia el nombre y la fecha | — |
| `SelectVenueUseCase` | Promotora | Elige el recinto y su aforo | — |
| `RunViabilitySimulationUseCase` | Promotora | Guarda la previsión y calcula el punto de equilibrio | — |
| `SetListingDraftUseCase` | Promotora | Crea o cambia la ficha de venta | — |
| `PlaceHoldUseCase` | Promotora | Pone el recinto en opción | — |
| `ConfirmShowUseCase` | Promotora | Confirma | — |
| `OpenSalesUseCase` | Promotora | Publica la ficha de venta | — |
| `StartExecutionUseCase`, `FinishShowUseCase` | Promotora | Empieza y termina el concierto | — |
| `SettleShowUseCase` | Promotora, módulo `expense` | Guarda el resultado real | — |
| `CancelShowUseCase` | Promotora | Cancela y apunta el motivo | — |
| `GetShowTimelineUseCase`, `AddLogEntryUseCase` | Promotora | Lee y amplía la bitácora | — |
| `ExpireShowHoldsUseCase` | Job | Devuelve a borrador las opciones caducadas | — |

## API REST

Todas las rutas son para el rol `PROMOTER`. Una producción de otra promotora responde 404 `SHOW_NOT_FOUND`.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/shows` | Crear |
| GET | `/api/v1/shows?status=&page=&size=` | Listado paginado, la más reciente primero |
| GET, PUT | `/api/v1/shows/{id}` | Leer; cambiar nombre y fecha |
| PUT | `/api/v1/shows/{id}/venue` | Elegir recinto y aforo |
| PUT | `/api/v1/shows/{id}/listing` | Guardar la ficha de venta (`multipart`) |
| POST | `/api/v1/shows/{id}/simulate` | Simular la viabilidad |
| POST | `/api/v1/shows/{id}/duplicate` | Duplicar |
| POST | `/api/v1/shows/{id}/{hold, confirm, open-sales, start-execution, finish, settle, cancel}` | Cambiar de estado |
| GET, POST | `/api/v1/shows/{id}/timeline` | Bitácora paginada, lo más antiguo primero |

## Integración con otros módulos

- **Ofrece** `ShowApi`: buscar una producción, por su id o por su evento, y liquidarla. La usan `expense` (al cerrar, en su misma
  transacción), `contract` y `email` (para enlazar documentos).
- **Ofrece** `ShowFinancesApi`: los datos, las cifras de cierre y los costes previstos de las producciones (`expense`).
- **Ofrece** `ShowDirectoryApi`: las producciones en una línea, para listarlas y buscarlas. La usa `overview`.
- **Usa** `VenueApi` (sala, aforo y si está verificada), `EventListingApi` (crear, cambiar y publicar la ficha de venta) y `EventApi`
  (leerla al duplicar).
- No publica ni escucha eventos.

## Persistencia

`shows` (V38, V51) y `show_log_entries` (V38). Los costes previstos y los adjuntos son columnas `jsonb`. `shows` tiene `version`
(V110): si dos cambios coinciden, el segundo recibe un 409. La bitácora solo se añade y no la necesita. Índices por promotora y
fecha de creación, por evento y, solo para las que están en opción, por caducidad.

## Adaptadores externos

No tiene. La portada la sube el módulo `event`, y se hace fuera de la transacción.

## Jobs programados

`ShowHoldScheduler`, cada minuto: devuelve a borrador las producciones cuya opción ha caducado. Cada una va en su transacción y se
vuelve a leer antes de cambiarla, así que repetirlo no cambia nada.

## Tests

- Dominio y casos de uso con los puertos en memoria: `ShowTest`, `ShowValueObjectsTest`, `ShowServicesTest`.
- Web: `ShowControllersTest`.
- Integración con PostgreSQL: `ShowLifecycleIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.show.**'
```

## Decisiones y limitaciones conocidas

- **Cancelar una producción no cancela su evento**: si estaba a la venta, sigue estándolo. Qué hacer con las entradas vendidas es una
  decisión de producto pendiente.
- **Cambiar el nombre o la fecha no cambia la ficha de venta**: hay que volver a guardarla. Hoy lo hace el frontend.
- **La opción es interna**: no avisa a la sala ni impide que otra promotora pida la misma fecha.
- **Los estados van en español** (`BORRADOR`, `EN_VENTA`...): están guardados así y los usa el frontend.
- **`CostCategory` es de este módulo**: en qué se gasta. En `finance`, si un coste es fijo o variable lo dice `CostType`.
