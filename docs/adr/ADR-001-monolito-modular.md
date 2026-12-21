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
en `com.gresk.modules.<modulo>`. Lo transversal vive en `com.gresk.shared` y, hoy, también en `com.gresk.infrastructure`.
Los módulos se comunican dentro del mismo proceso: lecturas síncronas y eventos de Spring para provocar efectos.

## Consecuencias

- Un solo despliegue, un solo repositorio y transacciones locales: menos operación y desarrollo más rápido.
- Los límites no los impone la red. Hoy hay módulos que importan clases internas de otros (por ejemplo, `finance`
  usa el dominio de `event` y `ticket`); solo algunos módulos tienen tests de ArchUnit.
- El objetivo es que cada módulo exponga un paquete `api` y que ArchUnit vigile el resto (ver ADR-006).
- Todos los módulos escalan juntos. Si uno necesitara escalar aparte, su `api` sería el punto de corte.

## Alternativas descartadas

- **Microservicios:** coste de operación y transacciones distribuidas sin una necesidad real de escala.
- **Monolito por capas técnicas:** mezcla los dominios y no deja ver qué depende de qué.
