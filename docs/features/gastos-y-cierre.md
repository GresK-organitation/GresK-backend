# Gastos y cierre de la producción

Lo que de verdad ha costado un concierto. Con todas las facturas revisadas, se cierra y queda liquidado.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant X as expense
    participant M as email
    participant S3 as Almacén privado
    participant F as finance
    participant S as show
    P->>X: POST /shows/{showId}/expenses/import-simulator
    P->>X: POST /shows/{showId}/expenses/{expenseId}/document
    alt viene de un correo
        X->>M: EmailAttachmentApi
    else viene del ordenador
        X->>M: AttachmentScreeningApi (antivirus)
        X->>S3: subir, fuera de la transacción
    end
    P->>X: POST /shows/{showId}/expenses/{expenseId}/approve
    P->>X: POST /shows/{showId}/expenses/pay
    X->>F: ArtistPaymentApi (si es el caché)
    P->>X: POST /shows/{showId}/close
    X->>X: concierto terminado y facturas revisadas
    X->>S: ShowApi.settle, en la misma transacción
    S-->>P: LIQUIDADO
```

## Módulos

- [`expense`](../../src/main/java/com/gresk/modules/expense/README.md): el registro de gastos y el cierre.
- [`show`](../../src/main/java/com/gresk/modules/show/README.md): los costes previstos y el estado de la producción.
- [`contract`](../../src/main/java/com/gresk/modules/contract/README.md): el caché de cada artista.
- [`finance`](../../src/main/java/com/gresk/modules/finance/README.md): los plazos y las liquidaciones del artista.
- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): la taquilla.
- [`email`](../../src/main/java/com/gresk/modules/email/README.md): los ficheros de los correos y el antivirus.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /expenses/summary` | Promotora | Los gastos de todas mis producciones |
| `GET /shows/{showId}/expenses` | Promotora | Los gastos de una producción |
| `POST /shows/{showId}/expenses` | Promotora | Añadir un gasto |
| `PUT /shows/{showId}/expenses/{expenseId}` | Promotora | Cambiar un gasto |
| `DELETE /shows/{showId}/expenses/{expenseId}` | Promotora | Borrar un gasto |
| `POST /shows/{showId}/expenses/import-simulator` | Promotora | Copiar los costes del simulador como gastos previstos |
| `POST /shows/{showId}/expenses/{expenseId}/document` | Promotora | Subir la factura de un gasto |
| `GET /shows/{showId}/expenses/{expenseId}/document` | Promotora | Enlace temporal a la factura o al contrato firmado |
| `POST /shows/{showId}/expenses/{expenseId}/approve` | Promotora | Aprobar un gasto revisado |
| `POST /shows/{showId}/expenses/{expenseId}/reopen` | Promotora | Deshacer el último paso |
| `POST /shows/{showId}/expenses/pay` | Promotora | Anotar gastos como pagados |
| `POST /shows/{showId}/close` | Promotora | Cerrar una producción |

## Reglas

- **Estados:** `MISSING` (sin importe) → `REVIEW` → `APPROVED` → `PAID`.
- **Cambiar la factura** de un gasto aprobado lo devuelve a revisión. Uno pagado no cambia: antes se deshace el pago.
- **El caché no se apunta a mano:** sale del contrato, su liquidación y sus plazos.
- **Para cerrar**, el concierto terminado y todas las facturas revisadas. Puede quedar algo por pagar.
- **Los porcentajes de la taquilla** van sin IVA, menos la comisión de venta, que va sobre lo que paga el público.
- **Factura repetida:** el mismo beneficiario con el mismo número, en cualquier producción, avisa con un 409. Se guarda con `confirmDuplicate`.
- **Los ingresos del cierre** van sin IVA. La respuesta trae la taquilla sin él (`netBoxOffice`) y lo facturado aparte (`invoicedIncome`).
- **Por transferencia** hace falta el IBAN.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `EXPENSE_RULE` | 422 | El estado del gasto o de la producción no lo permite |
| `DUPLICATE_EXPENSE_INVOICE` | 409 | Ya hay otra factura con ese número de ese beneficiario |
| `INVALID_EXPENSE` | 400 | Un dato del gasto no es válido |
| `INVALID_IBAN` | 400 | El IBAN no es correcto |
| `INVALID_CLOSING` | 400 | Los datos del cierre no son válidos |
| `ATTACHMENT_REJECTED` | 422 | El fichero no pasa la revisión |
| `EXPENSE_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- Anotar un pago no mueve dinero.
