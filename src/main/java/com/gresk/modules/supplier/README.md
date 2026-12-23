# Módulo supplier

Responsabilidad: que cada promotora tenga a mano a sus proveedores locales y sus precios para presupuestar un concierto.

## Funcionalidades

Para la promotora:

- Guardar proveedores con sus especialidades, la ciudad donde trabajan y con quién se habla.
- Añadir precios a su catálogo: qué es, cuánto cuesta, por qué se cobra y con cuánta antelación hay que pedirlo.
- Buscarlos por especialidad y ciudad.
- Dar de baja a uno: sigue en el directorio y en las cotizaciones donde ya estaba, pero no se le puede asignar nada nuevo.

## Modelo de dominio

- **`Supplier`** (agregado): necesita un nombre. Solo ofrece sus precios mientras está activo.
- **`CatalogItem`**: un precio con su `CatalogItemDetails` (categoría, nombre, importe, unidad, antelación y notas). No cambia una vez creado.
- **`SupplierContact`**: nombre, email y teléfono. Son datos personales, y cualquiera puede faltar.
- **`CatalogOffer`**: un precio y de quién es.

## Casos de uso

Todos son de la promotora y ninguno publica eventos.

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `RegisterSupplierUseCase` | Promotora | Alta en el directorio | — |
| `GetSupplierUseCase`, `SearchSuppliersUseCase` | Promotora | Uno; el directorio con filtros | — |
| `AddCatalogItemUseCase` | Promotora | Añade un precio | — |
| `DeactivateSupplierUseCase` | Promotora | Lo da de baja | — |

## API REST

Todo es para el rol `PROMOTER`. Lo de otra promotora responde 404.

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/suppliers` | `PROMOTER` | Alta |
| GET | `/api/v1/suppliers` | `PROMOTER` | Directorio paginado, con filtros `category`, `city` y `activeOnly` |
| GET | `/api/v1/suppliers/{id}` | `PROMOTER` | Uno, con sus precios |
| POST | `/api/v1/suppliers/{id}/catalog-items` | `PROMOTER` | Añadir un precio |
| PATCH | `/api/v1/suppliers/{id}/deactivate` | `PROMOTER` | Dar de baja |

`/api/v1/suppliers/usage-summary` y `/api/v1/suppliers/{id}/usage` son de `quotation`: dónde se ha usado cada uno sale de las cotizaciones.

## Integración con otros módulos

- **Ofrece** `SupplierApi`: el precio más barato de cada categoría y un precio concreto. Lo usa `quotation`.
- No usa la `api` de ningún módulo. No publica ni escucha eventos.

## Persistencia

`suppliers`, `supplier_specialties` y `supplier_catalog_items` (V35). V115 añade `version`, el orden de los precios, la comprobación de la
moneda y el índice del directorio.

## Adaptadores externos

Ninguno.

## Jobs programados

Ninguno.

## Tests

- Dominio: `SupplierTest`. Casos de uso con el repositorio en memoria: `SupplierServicesTest`. Web: `SupplierControllerTest`.
- Integración con PostgreSQL: `SupplierLifecycleIT`, con proveedores ajenos y dos precios a la vez.

```bash
./mvnw test -Dtest='com.gresk.modules.supplier.**'
```

## Decisiones y limitaciones conocidas

- **No se puede editar un proveedor ni retirar un precio.** Nunca ha habido endpoint para ello. La columna `active` de los precios existe y
  se respeta, pero hoy todos están en vigor.
- **Un proveedor de baja no se puede volver a activar** desde la app.
- **Dos precios añadidos a la vez** se guardan los dos.
