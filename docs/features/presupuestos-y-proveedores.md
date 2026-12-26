# Presupuestos y proveedores

A partir del rider del cabeza de cartel y de los precios de los proveedores, cuánto costará montar el concierto.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant S as supplier
    participant Q as quotation
    participant E as event
    participant R as rider
    P->>S: POST /suppliers
    P->>S: POST /suppliers/{supplierId}/catalog-items
    P->>Q: POST /events/{eventId}/quote
    Q->>E: EventApi (dueña y cabeza de cartel)
    Q->>R: RiderApi (último rider listo)
    Q-->>P: una línea por ítem, en DRAFT y sin proveedor
    P->>Q: GET /events/{eventId}/quote/suggestions
    Q->>S: SupplierApi (lo más barato por categoría)
    P->>Q: POST /events/{eventId}/quote/lines/{lineId}/supplier
    P->>Q: POST /events/{eventId}/quote/confirm
    Q-->>P: CONFIRMED, ya no cambia
```

## Módulos

- [`quotation`](../../src/main/java/com/gresk/modules/quotation/README.md): la cotización y el uso de cada proveedor.
- [`supplier`](../../src/main/java/com/gresk/modules/supplier/README.md): el directorio y sus precios.
- [`rider`](../../src/main/java/com/gresk/modules/rider/README.md): lo que hay que presupuestar.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): el concierto y su cartel.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /suppliers` | Promotora | Añadir un proveedor |
| `GET /suppliers` | Promotora | Mis proveedores |
| `GET /suppliers/{supplierId}` | Promotora | Un proveedor |
| `POST /suppliers/{supplierId}/catalog-items` | Promotora | Añadir un precio a su catálogo |
| `PATCH /suppliers/{supplierId}/deactivate` | Promotora | Dar de baja un proveedor |
| `POST /events/{eventId}/quote` | Promotora | Cotizar un concierto |
| `GET /events/{eventId}/quote` | Promotora | La cotización de un concierto |
| `GET /events/{eventId}/quote/suggestions` | Promotora | Proveedores sugeridos para lo que falta |
| `POST /events/{eventId}/quote/lines/{lineId}/supplier` | Promotora | Elegir quién pone una línea |
| `POST /events/{eventId}/quote/confirm` | Promotora | Confirmar la cotización |
| `GET /suppliers/usage-summary` | Promotora | Con qué proveedores he contado |
| `GET /suppliers/{supplierId}/usage` | Promotora | En qué conciertos he contado con un proveedor |

## Reglas

- **Una cotización por concierto y en una sola moneda.** El precio se copia: si cambia el catálogo, la cotización no.
- **El proveedor lo elige la promotora.** La cotización nace sin ninguno y sugiere el más barato de cada categoría.
- **Sin proveedor**, una línea cuenta cero.
- **Un proveedor de baja** sigue en las cotizaciones donde estaba, pero no se puede asignar.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `EVENT_HAS_NO_ARTIST` | 422 | El concierto no tiene cartel |
| `QUOTE_ALREADY_EXISTS` | 409 | Ya hay una cotización |
| `QUOTE_ALREADY_CONFIRMED` | 409 | Está confirmada y no se cambia |
| `QUOTE_CURRENCY_MISMATCH` | 422 | El precio va en otra moneda |
| `SUPPLIER_INACTIVE` | 422 | El proveedor está de baja |
| `QUOTE_NOT_FOUND` | 404 | El concierto no tiene cotización |

## Limitaciones conocidas

- No se puede regenerar si cambia el rider, ni editar un proveedor ya creado.
- El proveedor sugerido es el más barato de la categoría, no el que más se parece a lo que pide el rider.
