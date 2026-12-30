# Módulo finance

Responsabilidad: el dinero de un concierto. Cuánto se presupuesta, qué factura la promotora, qué le facturan sus proveedores y cuánto cobra
el artista. Los gastos reales de una producción los lleva `expense`.

## Funcionalidades

Para la promotora:

- Hacer el presupuesto de un concierto, con costes fijos y porcentajes de la taquilla, y ver su resultado (P&L).
- Emitir facturas de venta numeradas, descargarlas en PDF, marcarlas como cobradas y anularlas con una factura rectificativa.
- Registrar las facturas de sus proveedores, con aviso si se pasan de lo presupuestado.
- Liquidar con el artista según lo pactado: caché fijo, *versus*, reparto de taquilla o mínimo garantizado más porcentaje, y corregirla si estaba mal.
- Llevar el calendario de pagos de un contrato, con sus anticipos, su saldo y la retención de cada pago.

## Modelo de dominio

- **`EventFinancialPlan`** (agregado): el presupuesto, uno por concierto, con sus `CostLine`.
- **`Invoice`** (agregado): una factura emitida. Nace en `ISSUED` y pasa a `PAID` o a `CANCELLED`. Su contenido no cambia nunca.
- **`InvoiceCounter`** (agregado): por dónde va una serie de una promotora en un año.
- **`SupplierInvoice`** (agregado): `PENDING_REVIEW` → `VALIDATED` → `PAID`, o `DISPUTED`. Guarda su `BudgetDeviation`.
- **`SettlementAgreement`** (agregado): lo pactado (`DealTerms`), con una copia de los datos del contrato. Uno activo por contrato.
- **`Settlement`** (agregado): el cálculo de un acuerdo. `DRAFT` → `APPROVED` → `PAID`, o `VOIDED`.
- **`PaymentInstallment`** (agregado): un plazo de un contrato, `DEPOSIT` o `BALANCE`. Al pagarlo guarda su `Withholding`.

`ProfitAndLossCalculator` y `SettlementCalculator` hacen los cálculos, sin estado.

### Reglas del dinero

- **`BoxOffice`** separa la taquilla con IVA y sin él. Para el resultado solo cuenta sin él.
- Los importes son `BigDecimal` con dos decimales y su moneda. Se redondea con `HALF_EVEN`, y se suman importes ya redondeados.
- El IVA se redondea en cada línea. El total de una factura es la suma de sus líneas, y también la de sus bases y cuotas por tipo.
- La retención se redondea una vez, y lo que cobra el artista es la base menos lo retenido: siempre suman la base.
- Todo va en la moneda del concierto o del contrato. Mezclar monedas da 422.

### Facturación

El [RD 1619/2012](https://www.boe.es/buscar/act.php?id=BOE-A-2012-14696) pide numeración correlativa en cada serie, una serie propia para las
rectificativas (art. 6) y que la rectificativa identifique a la que corrige (art. 15).

- **Dos series por promotora y año:** `INV-2026-001` y `RECT-2026-001`.
- **Sin huecos:** el contador se bloquea en la misma transacción que guarda la factura. Si la factura falla, su número no se gasta.
- **En orden de fecha:** una factura no puede ser anterior a la última de su serie y año, ni llevar una fecha futura.
- **Inmutable:** el dominio no ofrece ningún cambio, y un disparador de la base de datos lo impide. Solo cambia si está cobrada.
- **Anular es rectificar:** se emite otra por el mismo importe en negativo. Si no estaba cobrada, las dos quedan en `CANCELLED`; si lo
  estaba, la rectificativa queda en `ISSUED` hasta que se devuelve el dinero.
- **El emisor se copia** de los datos fiscales de la promotora. Si faltan, no se puede facturar.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateEventFinancialPlanUseCase`, `GetEventFinancialPlanUseCase` | Promotora | Crear y ver el presupuesto | — |
| `AddCostLineUseCase`, `UpdateCostLineUseCase`, `RemoveCostLineUseCase` | Promotora | Sus costes | — |
| `GetProfitAndLossUseCase` | Promotora | El resultado del concierto | — |
| `IssueInvoiceUseCase`, `RectifyInvoiceUseCase`, `MarkInvoicePaidUseCase` | Promotora | Emitir, anular y cobrar | — |
| `ListEventInvoicesUseCase`, `GenerateInvoicePdfUseCase` | Promotora | Verlas y descargarlas | — |
| `RegisterSupplierInvoiceUseCase`, `ListEventSupplierInvoicesUseCase` | Promotora | Facturas de proveedor | — |
| `ValidateSupplierInvoiceUseCase`, `DisputeSupplierInvoiceUseCase`, `MarkSupplierInvoicePaidUseCase` | Promotora | Darlas por buenas, discutirlas y pagarlas | — |
| `CreateSettlementAgreementUseCase`, `VoidSettlementAgreementUseCase` | Promotora | Lo pactado con el artista | — |
| `CalculateSettlementUseCase`, `ApproveSettlementUseCase`, `VoidSettlementUseCase` | Promotora | Calcular, aprobar y anular la liquidación | — |
| `CorrectSettlementUseCase` | Promotora | Sustituir una liquidación sin pagar por otra | — |
| `GetSettlementUseCase`, `ListSettlementsUseCase` | Promotora | Ver las liquidaciones | — |
| `ScheduleDepositUseCase`, `PayInstallmentUseCase`, `CancelInstallmentUseCase`, `ListContractInstallmentsUseCase` | Promotora | Calendario de pagos | — |
| `CalculateWithholdingUseCase` | Promotora | Calcular una retención sin guardar nada | — |

## API REST

Todo es para el rol `PROMOTER` y cuelga de `/api/v1/finance`. Lo de otra promotora responde 404. Los listados van paginados.

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST, GET | `/events/{eventId}/plan` | `PROMOTER` | Crear y ver el presupuesto |
| POST | `/plans/{planId}/cost-lines` | `PROMOTER` | Añadir un coste |
| PUT, DELETE | `/plans/{planId}/cost-lines/{costLineId}` | `PROMOTER` | Cambiarlo o quitarlo |
| GET | `/events/{eventId}/pnl` | `PROMOTER` | Resultado del concierto |
| POST | `/invoices` | `PROMOTER` | Emitir una factura |
| GET | `/invoices/events/{eventId}` | `PROMOTER` | Las de un concierto |
| POST | `/invoices/{invoiceId}/rectify` | `PROMOTER` | Anularla; devuelve la rectificativa |
| POST | `/invoices/{invoiceId}/mark-paid` | `PROMOTER` | Marcarla como cobrada |
| GET | `/invoices/{invoiceId}/pdf` | `PROMOTER` | Descargarla |
| POST | `/supplier-invoices` | `PROMOTER` | Registrar una factura de proveedor |
| GET | `/supplier-invoices/events/{eventId}` | `PROMOTER` | Las de un concierto |
| POST | `/supplier-invoices/{invoiceId}/validate`, `/dispute`, `/mark-paid` | `PROMOTER` | Cambiar su estado |
| POST | `/settlements/agreements` | `PROMOTER` | Crear un acuerdo |
| DELETE | `/settlements/agreements/{agreementId}` | `PROMOTER` | Anularlo |
| POST | `/settlements/agreements/{agreementId}/calculate` | `PROMOTER` | Calcular su liquidación |
| GET | `/settlements`, `/settlements/{settlementId}` | `PROMOTER` | Ver las liquidaciones |
| POST | `/settlements/{settlementId}/approve`, `/void` | `PROMOTER` | Aprobarla o anularla |
| POST | `/settlements/{settlementId}/correct` | `PROMOTER` | Sustituirla por otra con los datos buenos |
| POST | `/installments/deposits` | `PROMOTER` | Programar un anticipo |
| GET | `/installments/contracts/{contractId}` | `PROMOTER` | Los plazos de un contrato |
| POST | `/installments/{installmentId}/pay`, `/cancel` | `PROMOTER` | Pagarlo o cancelarlo |
| POST | `/installments/withholding/calculate` | `PROMOTER` | Calcular una retención |

## Integración con otros módulos

- **Usa** `EventApi`, `TicketApi` (la taquilla), `ContractApi` y `CompanyProfileApi` (los datos fiscales).
- **Ofrece** `ArtistPaymentApi`, con la que `expense` paga al artista, y los tipos `CostSubcategory` y `WithholdingKind`.
- **Ofrece** `InstallmentApi`: los plazos de unos contratos (`overview`).
- **Ofrece** `ContractPaymentsApi`: lo liquidado y lo pagado de unos contratos (`expense`).
- **Ofrece** `InvoicedIncomeApi`: lo facturado aparte de las entradas (`expense`).
- **Necesita** `ProductionCostProvider`, los gastos reales y las cifras del cierre. Lo declara aquí y lo implementa `expense`, que ya usa este módulo.
- No publica ni escucha eventos.

## Persistencia

`event_financial_plans`, `cost_lines`, `settlement_agreements`, `settlements`, `payment_installments`, `invoices`, `supplier_invoices`
e `invoice_counters` (V10), con el IVA y la base del porcentaje (V18) y qué liquidación canceló cada plazo (V19). Un disparador impide cambiar o borrar una factura emitida.

## Adaptadores externos

Ninguno. `InvoicePdfRenderer` genera el PDF en memoria cada vez que se pide.

## Jobs programados

Ninguno.

## Tests

- Dominio: `InvoiceTest`, `SettlementCalculatorTest`, `ProfitAndLossCalculatorTest`, `WithholdingTest` y `EventFinancialPlanTest`, con los
  redondeos y los casos límite.
- Casos de uso: `BudgetServicesTest`, `InvoiceServicesTest` y `SettlementServicesTest`. Web y PDF: `FinanceControllersTest` e `InvoicePdfRendererTest`.
- Integración con PostgreSQL: `FinanceLifecycleIT`, con facturas y pagos a la vez.

```bash
./mvnw test -Dtest='com.gresk.modules.finance.**'
```

## Decisiones y limitaciones conocidas

- **Las facturas emitidas antes del 2026-12-24 se quedan como estaban:** sin datos del emisor, y las anuladas sin rectificativa. Conviene que las revise la gestoría.
- **La rectificación es total.** No se puede corregir solo una parte: se anula y se emite otra.
- **No se envía nada a la AEAT.** VeriFactu no está implementado.
- **Los tipos de retención por defecto son orientativos** (15 % de IRPF y 24 % de IRNR). La promotora puede cambiarlos en cada pago.
- **Los anticipos no se restan en la liquidación**, sino al aprobarla: el saldo que se crea es lo que falta por pagar.
- **La comisión de venta no puede dejar la taquilla neta en negativo:** se descuenta como mucho lo recaudado.
