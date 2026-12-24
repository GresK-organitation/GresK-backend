# Decisiones de arquitectura (ADR)

Por qué el proyecto es como es. Una decisión no se edita cuando cambia: se escribe otra que la sustituye.

| ADR | Decisión | Estado |
|---|---|---|
| [001](ADR-001-monolito-modular.md) | Un monolito modular, no microservicios | Aceptada |
| [002](ADR-002-arquitectura-hexagonal.md) | Arquitectura hexagonal en cada módulo, con Spring MVC y JPA | Aceptada |
| [003](ADR-003-flyway-migraciones.md) | El esquema solo lo cambia Flyway | Aceptada |
| [004](ADR-004-reactive-stack-promoter.md) | WebFlux y R2DBC en `promoter` | Sustituida por la 002 |
| [005](ADR-005-event-module-decisions.md) | Dominio rico y máquina de estados en `event` | Aceptada en parte: lo reactivo, sustituido por la 002 |
| [006](ADR-006-convenciones-de-codigo.md) | Unas mismas convenciones de código para todos los módulos | Aceptada |
| [007](ADR-007-registro-de-eventos.md) | Límites con Spring Modulith y registro de eventos con reintentos | Aceptada |
| [008](ADR-008-despliegue-vercel-render.md) | La web en Vercel y la API en Render | Aceptada por defecto, por confirmar |
| [009](ADR-009-observabilidad.md) | Logs propios en JSON, Sentry y Prometheus, sin datos personales | Aceptada |

## Escribir una

Hace falta cuando la decisión afecta a varios módulos, es cara de deshacer o alguien preguntará el porqué. Copia la forma de la [007](ADR-007-registro-de-eventos.md): contexto,
decisión, consecuencias y alternativas descartadas. Usa el siguiente número y añádela a esta tabla.
