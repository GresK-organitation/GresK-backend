# ADR-009: Logs en JSON, Sentry y Prometheus, sin datos personales

| Campo        | Valor |
|--------------|-------|
| **Estado**   | Aceptado |
| **Fecha**    | 2026-12-24 |
| **Afecta a** | Los dos repositorios |

## Contexto

En producción no había forma de saber que algo fallaba sin que alguien lo contara, y `/actuator/health` daba 503 si se caía un tercero.

## Decisión

- **Logs en JSON** con el formateador de Spring Boot, sin otra librería, y un seudónimo en lugar de la cuenta.
- **Sentry** para los errores, detrás de un filtro nuestro que quita todo lo que puede identificar a alguien.
- **Prometheus** para las métricas, con un token que solo abre esa ruta. Los contadores de negocio van en un aspecto en `infrastructure/metrics`, para no meter métricas en los casos de uso.
- **Un tercero caído es `DEGRADED`,** no `DOWN`, y no cuenta para `liveness`.

## Consecuencias

- Sentry da menos contexto que de costumbre: ni usuario ni petición. Para eso está el `traceId`, que lleva a los logs.
- Los contadores empiezan de cero en cada reinicio. Prometheus lo sabe tratar, pero no son contabilidad: para eso está la base de datos.
- El seudónimo es un dato personal para quien tenga la base, así que los logs se tratan con el mismo cuidado y no se guardan sin límite.

## Alternativas descartadas

- **OpenTelemetry con trazas distribuidas:** GresK es un solo proceso; con el `traceId` basta.
- **Las trazas y grabaciones de sesión de Sentry:** recogen mucho más de lo que hace falta y cuestan aparte.
- **Un servicio todo en uno (Datadog, New Relic):** más caro que el resto del despliegue.
