# ADR-003: Flyway para las migraciones de base de datos

| Campo        | Valor |
|--------------|-------|
| **Estado**   | Aceptado |
| **Fecha**    | 2026-12-21 (documenta una decisión tomada al inicio del proyecto) |
| **Afecta a** | Esquema de PostgreSQL de todos los entornos |

> Escrito a posteriori: el contexto se ha deducido del código y de `docs/engineering/legacy-context.md`.

## Contexto

El esquema evoluciona a la vez que el código y tiene que ser idéntico en local, en los tests y en producción.
Hibernate puede crear tablas por su cuenta (`ddl-auto: update`), pero eso no deja historial, no migra datos y
esconde diferencias entre entornos: en desarrollo llegó a crear columnas que no estaban en ninguna migración
(se retiraron con otra migración).

## Decisión

- El esquema se cambia solo con migraciones SQL en `src/main/resources/db/migration` (`V<n>__descripcion.sql`).
- Hibernate no modifica el esquema: `ddl-auto: validate` en desarrollo y en producción.
- Una migración ya publicada no se edita nunca; un error se corrige con otra migración.
- `clean` está desactivado en todos los entornos (`spring.flyway.clean-disabled: true`).
- Los tests de integración aplican las migraciones reales sobre PostgreSQL con Testcontainers.

## Consecuencias

- Una entidad que no cuadra con el esquema impide arrancar, en lugar de alterar la base de datos en silencio.
- Cada cambio de entidad exige su migración.
- Las normas para escribir migraciones y las instrucciones para crear una base nueva están en [`database.md`](../database.md).

## Consolidación (2026-12-24)

Las 123 primeras migraciones se sustituyeron por doce, una por área y otra con los datos de referencia. Fue una excepción a la regla de no
editar lo publicado, que solo vale mientras no haya datos reales que conservar. Los datos de ejemplo, que se insertaban en todos los entornos, están
ahora en `db/seed-dev` y solo los carga el perfil `dev`. Las bases anteriores hay que crearlas de nuevo o trasladarlas.
