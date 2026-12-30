# Módulo expense

Responsabilidad: lo que de verdad cuesta una producción. Junta en un registro los gastos que apunta la promotora y el caché de sus artistas, y con él se
cierra el concierto. El presupuesto, las facturas y las liquidaciones los lleva `finance`.

## Funcionalidades

Para la promotora:

- Ver todos los gastos de una producción con lo previsto, lo real y lo que queda por pagar, y los totales de todas sus producciones.
- Añadir gastos, cambiarlos y borrarlos, o copiar los costes del simulador como previstos.
- Adjuntar la factura desde el ordenador o desde un correo, y abrirla con un enlace temporal.
- Aprobar cada gasto, anotar varios como pagados a la vez y deshacer un paso.
- Pagar al artista su siguiente plazo desde el mismo sitio.
- Cerrar la producción cuando no falta ninguna factura.

## Modelo de dominio

- **`Expense`** (agregado): un gasto apuntado. `MISSING` (sin importe) → `REVIEW` → `APPROVED` → `PAID`.
- **`ArtistFee`**: el caché de un artista. No se guarda: sale de su contrato, su liquidación y sus plazos. Solo se guardan sus `ArtistFeeExtras` (IVA,
  retención, IBAN y nota).
- **`ExpenseRegister`**: los gastos de una producción con sus `ExpenseTotals`. Decide qué impide cerrarla.
- **`ExpenseCalculator`**: IVA, retención y lo previsto como porcentaje de la taquilla.

Reglas:

- Cambiar algo de la factura de un gasto aprobado lo devuelve a `REVIEW`.
- Los importes de un gasto pagado no cambian: antes hay que deshacer el pago.
- Se cierra con el concierto terminado y todas las facturas revisadas. Puede quedar algo por pagar.
- La misma factura del mismo beneficiario avisa antes de guardarse dos veces.
- Con la producción cerrada solo se paga, o se completa una factura que faltaba.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `GetExpenseRegisterUseCase`, `ListExpenseRegistersUseCase` | Promotora | Los gastos de una producción y los totales de todas | — |
| `CreateExpenseUseCase`, `UpdateExpenseUseCase`, `DeleteExpenseUseCase` | Promotora | Apuntar, cambiar y borrar | — |
| `ImportPlannedCostsUseCase` | Promotora | Copiar los costes del simulador | — |
| `ApproveExpenseUseCase`, `ReopenExpenseUseCase` | Promotora | Aprobar y deshacer el último paso | — |
| `PayExpensesUseCase` | Promotora | Anotar varios como pagados: o todos o ninguno | — |
| `AttachExpenseDocumentUseCase`, `GetExpenseDocumentUrlUseCase` | Promotora | Subir la factura y abrirla | — |
| `CloseProductionUseCase` | Promotora | Liquidar la producción con sus costes reales | — |

## API REST

Todo es para el rol `PROMOTER`, bajo `/api/v1`. Lo de otra promotora responde 404.

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/expenses/summary` | `PROMOTER` | Los totales de cada producción |
| GET, POST | `/shows/{showId}/expenses` | `PROMOTER` | Ver los gastos y añadir uno |
| PUT, DELETE | `/shows/{showId}/expenses/{expenseId}` | `PROMOTER` | Cambiarlo o borrarlo |
| POST | `/shows/{showId}/expenses/{expenseId}/approve`, `/reopen` | `PROMOTER` | Aprobarlo o deshacer el último paso |
| POST | `/shows/{showId}/expenses/pay` | `PROMOTER` | Anotar gastos como pagados |
| POST | `/shows/{showId}/expenses/import-simulator` | `PROMOTER` | Copiar los costes del simulador |
| POST, GET | `/shows/{showId}/expenses/{expenseId}/document` | `PROMOTER` | Subir la factura y su enlace temporal |
| POST | `/shows/{showId}/close` | `PROMOTER` | Cerrar la producción |

## Integración con otros módulos

- **Usa** `ShowFinancesApi` y `ShowApi` (`show`), `EventApi`, `TicketApi` (la taquilla), `PerformanceFeeApi` y `ContractApi` (`contract`),
  `ContractPaymentsApi`, `ArtistPaymentApi` e `InvoicedIncomeApi` (`finance`), `EmailAttachmentApi` y `AttachmentScreeningApi` (`email`).
- **Implementa** `ProductionCostProvider`, de `finance`: los gastos reales de un concierto y las cifras de su cierre.
- No tiene `api`, y no publica ni escucha eventos.

## Persistencia

`production_expenses` (V10), con `version`. Índices por producción y por promotora y estado.

## Adaptadores externos

Las facturas van al almacén privado de `shared`. Se suben y se borran fuera de la transacción; si la transacción falla, se borra lo subido.

## Jobs programados

Ninguno.

## Tests

- Dominio: `ExpenseTest` y `ExpenseCalculatorTest`. Casos de uso: `ExpenseServicesTest`. Web: `ExpenseControllersTest`.
- Integración con PostgreSQL: `ExpenseRegisterIT`, el recorrido entero por HTTP. Es anterior al refactor y no se ha tocado.

```bash
./mvnw test -Dtest='Expense*Test'
```

## Decisiones y limitaciones conocidas

- **Aquí se redondea con `HALF_UP`**, no con `HALF_EVEN` como en `finance`. Es como se calculaba, y cambiarlo movería céntimos de gastos ya apuntados.
- **La validación de los datos está en el dominio**, no en los `*Request`, para que la app reciba los mismos códigos de error que antes.
- **Anotar un pago no mueve dinero.** Solo registra que la promotora lo ha hecho.
- **«Hoy» es el de Madrid**, no el del servidor.
