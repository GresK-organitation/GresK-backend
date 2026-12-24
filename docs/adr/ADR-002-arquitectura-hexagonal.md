# ADR-002: Arquitectura hexagonal en cada módulo

| Campo        | Valor |
|--------------|-------|
| **Estado**   | Aceptado |
| **Fecha**    | 2026-12-21 (documenta una decisión tomada al inicio del proyecto) |
| **Afecta a** | Todos los módulos |

> Escrito a posteriori: el contexto se ha deducido del código y de la documentación que había entonces.

## Contexto

El backend depende de muchos servicios externos (Cloudinary, Gmail, Google Calendar, Outlook, Spotify, Anthropic, S3)
y tiene reglas de negocio propias: ciclo de vida de eventos y producciones, liquidaciones, descuentos. Esas reglas
deben poder probarse sin base de datos ni red, y los proveedores deben poder cambiarse.

## Decisión

Cada módulo se divide en tres capas con las dependencias hacia dentro:

```
infrastructure  ->  application  ->  domain
```

- `domain`: agregados, value objects, servicios de dominio y puertos de salida. Java puro.
- `application`: casos de uso, commands y DTOs. Orquesta el dominio y abre las transacciones.
- `infrastructure`: controllers, persistencia JPA, clientes externos, listeners y jobs.

La pila es Spring MVC + Spring Data JPA + Flyway. La pila reactiva descrita en ADR-004 y ADR-005 ya no se usa.

## Consecuencias

- El dominio y los casos de uso se prueban sin levantar Spring.
- Un proveedor se cambia escribiendo otro adaptador (almacenamiento S3 o en memoria para tests, por ejemplo).
- Hay más clases y mapeos entre entidad JPA y dominio.
- Todos los módulos tienen la misma forma, la que fija [ADR-006](ADR-006-convenciones-de-codigo.md). Un ejemplo de punta a punta está en [`architecture.md`](../architecture.md).
