# Gresk Backend

[![CI](https://github.com/GresK-organitation/GresK-backend/actions/workflows/ci.yml/badge.svg?branch=dev)](https://github.com/GresK-organitation/GresK-backend/actions/workflows/ci.yml)

API REST del proyecto Gresk, construida con Spring Boot 3, Java 21 y PostgreSQL 15.

---

## Requisitos

- [Docker](https://www.docker.com/products/docker-desktop) (incluye Docker Compose)
- Java 21
- Maven 3.9+

---

## Levantar el entorno local

### 1. Configurar variables de entorno

```bash
cp .env.example .env
```

Rellena los valores. `.env.example` explica para qué sirve cada variable y cuáles son obligatorias.
El `.env` **nunca** se sube al repositorio.

### 2. Levantar la base de datos

```bash
docker compose up -d
```

| Servicio   | URL                   | Descripción             |
|------------|-----------------------|-------------------------|
| PostgreSQL | `localhost:5432`      | Base de datos principal |
| pgAdmin    | http://localhost:5050 | Interfaz web de la BD   |

Los puertos se cambian con `POSTGRES_PORT` y `PGADMIN_PORT`. pgAdmin espera a que PostgreSQL esté listo.

### 3. Arrancar la aplicación

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

La aplicación lee el `.env` sola y Flyway crea el esquema en el primer arranque. Si tu base es anterior al 2026-12-24, no arrancará: sigue
[`docs/database.md`](docs/database.md#bases-creadas-antes-de-la-consolidación). Swagger UI está en
http://localhost:8080/swagger-ui.html.

---

## Perfiles

| Perfil | Uso | Particularidades |
|--------|-----|------------------|
| `dev`  | Local | Crea el administrador de `ADMIN_EMAIL`/`ADMIN_PASSWORD` y carga datos de ejemplo; Actuator expone `health,info,metrics,flyway` |
| `prod` | Producción | Swagger UI y `/v3/api-docs` desactivados; Actuator solo expone `health` |
| `test` | Tests de integración | PostgreSQL con Testcontainers |

En todos, Hibernate no toca el esquema: `ddl-auto: validate` en los tres perfiles y cambios solo con migraciones Flyway ([`docs/database.md`](docs/database.md)).

---

## Verificar los cambios

```bash
./mvnw -B verify
```

Necesita Docker en marcha (Testcontainers), pero no un `.env`. Ejecuta:

- **Unitarios y de arquitectura** (`*Test`, Surefire). Solo estos: `./mvnw test`.
- **Integración** (`*IT`, Failsafe): extienden `AbstractIntegrationTest`, con un PostgreSQL compartido y dobles de los
  servicios externos.
- **Cobertura** de ambos en `target/site/jacoco/index.html`.

El build falla si se rompe una regla de arquitectura, si un módulo usa a otro sin declararlo ([`docs/modules`](docs/modules/README.md)) o si la
cobertura baja del 70 % en total o del 80 % en algún paquete de `domain` o `application`.

Para probar los flujos principales contra un servidor local hay un
smoke test en `scripts/smoke_test.sh`.

---

## Docker

```bash
docker build -t gresk-backend .
```

La imagen se ejecuta con un usuario sin privilegios y comprueba su estado en `/actuator/health/liveness`.

---

## Parar el entorno

```bash
docker compose down        # Para los contenedores (los datos se conservan)
docker compose down -v     # Para los contenedores Y borra los datos
```

---

## Documentación

- `docs/engineering/conventions.md`: normas de código.
- `docs/engineering/module-checklist.md`: cuándo un módulo está terminado.
- `docs/engineering/refactor-plan.md`: estado del refactor.
- `docs/database.md`: esquema, migraciones, datos de ejemplo y cómo recrear la base.
- `docs/security.md`: sesiones, roles, endpoints públicos, límites e incidentes.
- `docs/deployment.md`: dominios, variables y proxy en producción.
- `docs/adr/`: decisiones de arquitectura.
