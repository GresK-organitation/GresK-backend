# ADR-001: Monolito modular

| Campo        | Valor |
|--------------|-------|
| **Estado**   | Aceptado |
| **Fecha**    | 2026-12-21 (documenta una decisión tomada al inicio del proyecto) |
| **Afecta a** | Todo el backend |

> Escrito a posteriori: el contexto se ha deducido del código y de `docs/engineering/legacy-context.md`.

## Contexto

GresK cubre dominios distintos (cuentas, eventos, entradas, contratos, riders, finanzas, comunidad…) con un equipo
muy pequeño y un producto que todavía cambia mucho. Los dominios se necesitan entre sí: una producción enlaza con
su evento, sus contratos, sus gastos y su liquidación.

## Decisión

Un único desplegable Spring Boot con una sola base de datos PostgreSQL, dividido en módulos por dominio de negocio
en `com.gresk.modules.<modulo>`. Lo transversal vive en `com.gresk.shared`.
Los módulos se comunican dentro del mismo proceso: lecturas síncronas y eventos de Spring para provocar efectos.

## Consecuencias

- Un solo despliegue, un solo repositorio y transacciones locales: menos operación y desarrollo más rápido.
- Los límites no los impone la red, sino el build: cada módulo expone un paquete `api`, y ArchUnit y Spring Modulith vigilan el resto
  (ver ADR-006, ADR-007 y [`docs/modules`](../modules/README.md)).
- Todos los módulos escalan juntos. Si uno necesitara escalar aparte, su `api` sería el punto de corte.

## Alternativas descartadas

- **Microservicios:** coste de operación y transacciones distribuidas sin una necesidad real de escala.
- **Monolito por capas técnicas:** mezcla los dominios y no deja ver qué depende de qué.
