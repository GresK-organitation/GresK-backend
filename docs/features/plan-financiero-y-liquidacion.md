# Plan financiero, facturas y liquidación

Cuánto se presupuesta, qué se factura y cuánto cobra el artista.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant F as finance
    participant C as contract
    participant T as ticket
    P->>F: POST /finance/events/{eventId}/plan
    P->>F: POST /finance/plans/{planId}/cost-lines
    P->>F: GET /finance/events/{eventId}/pnl
    F->>T: TicketApi (taquilla real)
    F-->>P: previsto frente a real
    P->>F: POST /finance/settlements/agreements
    F->>C: ContractApi (firmado y con evento)
    P->>F: POST /finance/settlements/agreements/{agreementId}/calculate
    F->>T: TicketApi (taquilla)
    F->>F: SettlementCalculator
    F-->>P: liquidación en DRAFT
    P->>F: POST /finance/settlements/{settlementId}/approve
    F->>F: anula los plazos pendientes y crea uno con el resto
    P->>F: POST /finance/installments/{installmentId}/pay
    F-->>P: PAID, con su retención
```

## Módulos

- [`finance`](../../src/main/java/com/gresk/modules/finance/README.md): presupuesto, facturas, liquidaciones y plazos.
- [`contract`](../../src/main/java/com/gresk/modules/contract/README.md): el contrato firmado y los datos fiscales de la promotora.
- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): la taquilla.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): el concierto y su moneda.
- [`expense`](../../src/main/java/com/gresk/modules/expense/README.md): aporta los gastos reales y paga al artista.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /finance/events/{eventId}/plan` | Promotora | Abrir el presupuesto de un concierto |
| `GET /finance/events/{eventId}/plan` | Promotora | El presupuesto de un concierto |
| `POST /finance/plans/{planId}/cost-lines` | Promotora | Añadir un coste |
| `PUT /finance/plans/{planId}/cost-lines/{costLineId}` | Promotora | Cambiar un coste |
| `DELETE /finance/plans/{planId}/cost-lines/{costLineId}` | Promotora | Quitar un coste |
| `GET /finance/events/{eventId}/pnl` | Promotora | Cómo va el dinero de un concierto |
| `POST /finance/invoices` | Promotora | Emitir una factura |
| `GET /finance/invoices/events/{eventId}` | Promotora | Las facturas emitidas de un concierto |
| `GET /finance/invoices/{invoiceId}/pdf` | Promotora | Descargar una factura en PDF |
| `POST /finance/invoices/{invoiceId}/mark-paid` | Promotora | Marcar una factura como cobrada |
| `POST /finance/invoices/{invoiceId}/rectify` | Promotora | Rectificar una factura |
| `POST /finance/supplier-invoices` | Promotora | Registrar una factura recibida |
| `GET /finance/supplier-invoices/events/{eventId}` | Promotora | Las facturas recibidas de un concierto |
| `POST /finance/supplier-invoices/{invoiceId}/validate` | Promotora | Dar por buena una factura |
| `POST /finance/supplier-invoices/{invoiceId}/dispute` | Promotora | Disputar una factura |
| `POST /finance/supplier-invoices/{invoiceId}/mark-paid` | Promotora | Marcar una factura validada como pagada |
| `POST /finance/settlements/agreements` | Promotora | Pactar cómo se reparte la taquilla |
| `DELETE /finance/settlements/agreements/{agreementId}` | Promotora | Anular un acuerdo |
| `POST /finance/settlements/agreements/{agreementId}/calculate` | Promotora | Calcular la liquidación |
| `GET /finance/settlements` | Promotora | Mis liquidaciones |
| `GET /finance/settlements/{settlementId}` | Promotora | Una liquidación |
| `POST /finance/settlements/{settlementId}/approve` | Promotora | Aprobar una liquidación |
| `POST /finance/settlements/{settlementId}/void` | Promotora | Anular una liquidación |
| `POST /finance/installments/deposits` | Promotora | Apuntar un anticipo |
| `GET /finance/installments/contracts/{contractId}` | Promotora | El calendario de pagos de un contrato |
| `POST /finance/installments/{installmentId}/pay` | Promotora | Anotar el pago de un plazo |
| `POST /finance/installments/{installmentId}/cancel` | Promotora | Cancelar un plazo pendiente |
| `POST /finance/installments/withholding/calculate` | Promotora | Calcular una retención |

## Reglas

- **Qué cobra el artista**, sobre la taquilla neta (bruta menos comisión):

  | Acuerdo | Cálculo |
  |---|---|
  | `FLAT_FEE` | El caché fijo |
  | `VERSUS` | Lo mayor entre el garantizado y el porcentaje |
  | `DOOR_SPLIT` | El porcentaje |
  | `GUARANTEED_MIN_PLUS_PERCENTAGE` | El garantizado más el porcentaje de lo que pase del umbral |

- **Al aprobar la liquidación** se descuenta lo ya pagado, y el resto queda en un solo plazo.
- **Facturas de venta:** series `INV-AAAA-NNN` y `RECT-AAAA-NNN`, sin huecos, en orden de fecha e inmutables. Anular es emitir una rectificativa por el total.
- **Facturas de proveedor:** `PENDING_REVIEW` → `VALIDATED` → `PAID`, o `DISPUTED`, con aviso si se pasan de lo presupuestado.
- **Dinero:** dos decimales, siempre con moneda y redondeo `HALF_EVEN`. No se mezclan monedas.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `FINANCIAL_PLAN_ALREADY_EXISTS` | 409 | El concierto ya tiene plan |
| `FINANCE_CURRENCY_MISMATCH` | 422 | Se mezclan monedas |
| `LINKED_CONTRACT_NOT_ELIGIBLE` | 422 | El contrato no está firmado o no tiene evento |
| `SETTLEMENT_AGREEMENT_ALREADY_ACTIVE` | 409 | Ese contrato ya tiene un acuerdo activo |
| `INVALID_SETTLEMENT_STATUS_TRANSITION` | 422 | La liquidación no admite ese paso |
| `INVOICE_ISSUER_INCOMPLETE` | 422 | Faltan los datos fiscales de la promotora |
| `INVOICE_DATE_OUT_OF_ORDER` | 422 | La fecha es anterior a la última factura |
| `INVOICE_ALREADY_RECTIFIED` | 409 | Ya está rectificada |
| `COST_LINE_IN_USE` | 409 | Hay facturas en esa línea de coste |
| `SETTLEMENT_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- **Pagar solo lo anota:** GresK no mueve dinero ni genera remesas SEPA.
- **No se envía nada a la AEAT:** VeriFactu no está implementado.
- La rectificación es siempre por el total.
