# Módulo quotation

Responsabilidad: decir a la promotora cuánto le va a costar montar un concierto, a partir del rider del artista y de los precios de sus
proveedores.

## Funcionalidades

Para la promotora:

- Generar la cotización de un concierto: una línea por cada ítem del último rider listo del cabeza de cartel, sin proveedor. Para lo que falta sugiere el más barato, y elige la promotora.
- Elegir a mano otro proveedor y otro precio para una línea.
- Confirmarla: desde ese momento no se cambia.
- Ver con qué proveedores ha contado, en qué conciertos y por cuánto.

## Modelo de dominio

- **`EventQuote`** (agregado): una por concierto y en una sola moneda. Pasa de `DRAFT` a `CONFIRMED`, y no vuelve.
- **`QuoteLine`**: el ítem del rider tal como estaba al cotizar, y quién lo pone. Sin proveedor cuenta cero.
- **`SupplierAssignment`**: proveedor, precio del catálogo y copia de su importe. Si luego cambia el catálogo, la cotización no.
- **`SupplierUsageSummary`** y **`SupplierUsageLine`**: modelo de lectura del uso de cada proveedor.

Los importes son `Money`: céntimos exactos, redondeo `HALF_EVEN`. El total es la suma de los subtotales ya redondeados.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `GenerateEventQuoteUseCase` | Promotora | Cotiza un concierto | — |
| `GetEventQuoteUseCase` | Promotora | La cotización | — |
| `SuggestSuppliersUseCase` | Promotora | El más barato para cada línea sin proveedor | — |
| `AssignSupplierUseCase` | Promotora | Cambia quién pone una línea | — |
| `ConfirmEventQuoteUseCase` | Promotora | La cierra | — |
| `SummarizeSupplierUsageUseCase`, `ListSupplierUsageUseCase` | Promotora | Uso de los proveedores | — |

## API REST

Todo es para el rol `PROMOTER`. Lo de otra promotora responde 404.

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/events/{eventId}/quote` | `PROMOTER` | Generar |
| GET | `/api/v1/events/{eventId}/quote` | `PROMOTER` | Verla |
| GET | `/api/v1/events/{eventId}/quote/suggestions` | `PROMOTER` | Proveedores sugeridos |
| POST | `/api/v1/events/{eventId}/quote/lines/{lineId}/supplier` | `PROMOTER` | Elegir proveedor |
| POST | `/api/v1/events/{eventId}/quote/confirm` | `PROMOTER` | Confirmar |
| GET | `/api/v1/suppliers/usage-summary` | `PROMOTER` | Resumen por proveedor, paginado |
| GET | `/api/v1/suppliers/{supplierId}/usage` | `PROMOTER` | Sus líneas, paginadas |

## Integración con otros módulos

- **Usa** `EventApi` (de quién es el concierto y quién toca), `RiderApi` (el último rider listo) y `SupplierApi` (los precios).
- No ofrece `api`, ni publica ni escucha eventos.
- El uso de proveedores lee por SQL el título y la fecha de `events`, para poder ordenar y paginar en la base de datos.

## Persistencia

`event_quotes`, con `version`, y `quote_lines`, que guardan su orden (V7).

## Adaptadores externos

Ninguno.

## Jobs programados

Ninguno.

## Tests

- Dominio: `EventQuoteTest`, con los cálculos y sus casos límite. Casos de uso: `QuotationServicesTest`. Web: `QuotationControllersTest`.
- Integración con PostgreSQL: `QuotationLifecycleIT`, con cotizaciones ajenas, monedas mezcladas y peticiones a la vez.

```bash
./mvnw test -Dtest='com.gresk.modules.quotation.**'
```

## Decisiones y limitaciones conocidas

- **El subtotal es siempre precio por cantidad**, también en los precios cerrados (`FLAT`), por día o por hora. Es lo que ha hecho siempre;
  cambiarlo es una decisión de producto.
- **La sugerencia es el más barato de la categoría**, no el que más se parece a lo que pide el rider.
- **No se puede regenerar** si cambia el rider, ni volver a abrir una confirmada.
- **No se mezclan monedas**: un precio en otra moneda no se puede asignar, y los totales por proveedor van separados.
