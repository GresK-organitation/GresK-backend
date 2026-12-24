# GresK Backend

Spring Boot 3.4 (MVC + JPA), Java 21, PostgreSQL 15 y Flyway. Monolito modular con arquitectura hexagonal.

- Normas de código: `docs/engineering/conventions.md` (obligatorias para todo código nuevo).
- Cuándo un módulo está terminado: `docs/engineering/module-checklist.md`.
- Estado del refactor por fases y módulos: `docs/engineering/refactor-plan.md`.
- Decisiones de arquitectura: `docs/adr/`. Resto de la documentación: `docs/`.
- Verificación antes de cada push: `./mvnw -B verify` (Java 21 y Docker en marcha para Testcontainers).
- Nunca edites una migración Flyway existente: crea otra (`docs/database.md`). Nunca subas secretos: `.env` está fuera de git.
