# GresK Backend

Spring Boot 3.5 (MVC + JPA), Java 21, PostgreSQL 15 y Flyway. Monolito modular con arquitectura hexagonal.

- Normas de código: `docs/engineering/conventions.md` (obligatorias para todo código nuevo).
- Cuándo un módulo está terminado: `docs/engineering/module-checklist.md`.
- Estado del refactor por fases y módulos: `docs/engineering/refactor-plan.md`.
- Mapa del proyecto: `docs/architecture.md`, `docs/modules.md` y `docs/features/`. Decisiones de arquitectura: `docs/adr/`.
- Si cambias una ruta, un código de error o un flujo, actualiza su página de `docs/features` (`DocumentationTest` comprueba rutas, códigos y enlaces).
- Verificación antes de cada push: `./mvnw -B verify` (Java 21 y Docker en marcha para Testcontainers).
- Nunca edites una migración Flyway existente: crea otra (`docs/database.md`). Nunca subas secretos: `.env` está fuera de git.
