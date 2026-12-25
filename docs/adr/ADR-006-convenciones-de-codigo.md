# ADR-006: Convenciones de código

| Campo        | Valor |
|--------------|-------|
| **Estado**   | Aceptado |
| **Fecha**    | 2026-12-21 |
| **Afecta a** | Todo el backend |

## Contexto

Los módulos se han escrito en momentos distintos y no siguen la misma forma: hay carpetas con nombres diferentes
para lo mismo (`adapters`, `persitence`, `jpa`, `rest`…), casos de uso con y sin interfaz, y módulos que importan
clases internas de otros. Eso encarece cada cambio y hace difícil saber cuándo un módulo está terminado.

## Decisión

- [`docs/engineering/conventions.md`](../engineering/conventions.md) es la norma del proyecto: estructura, dependencias,
  nombres, persistencia, API REST, seguridad, eventos, jobs, errores, tests y documentación.
- [`docs/engineering/module-checklist.md`](../engineering/module-checklist.md) define cuándo un módulo está terminado.
- La migración se hace por fases, módulo a módulo, y su estado se lleva en
  [`docs/engineering/refactor-plan.md`](../engineering/refactor-plan.md).
- Lo que se pueda comprobar automáticamente se comprueba con ArchUnit. Las violaciones que ya
  existían se congelaron y se eliminaron por fases. Desde el 2026-12-24 no queda ninguna y las reglas son estrictas.

## Consecuencias

- El código nuevo sigue la norma desde el primer día; el existente convive con ella hasta que le toque su fase.
- Durante la migración habrá dos estilos en el repositorio.
- Cambiar una convención exige actualizar el documento y, si es de arquitectura, otra ADR.
