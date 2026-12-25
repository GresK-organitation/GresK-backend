# GresK · Backend

[![CI](https://github.com/GresK-organitation/GresK-backend/actions/workflows/ci.yml/badge.svg?branch=dev)](https://github.com/GresK-organitation/GresK-backend/actions/workflows/ci.yml)
[![Seguridad](https://github.com/GresK-organitation/GresK-backend/actions/workflows/security.yml/badge.svg?branch=dev)](https://github.com/GresK-organitation/GresK-backend/actions/workflows/security.yml)
[![Cobertura mínima: 70 %](https://img.shields.io/badge/cobertura-%E2%89%A5%2070%20%25%20(la%20exige%20la%20CI)-black)](docs/testing.md#cobertura)
[![Licencia: propietaria](https://img.shields.io/badge/licencia-propietaria-black)](LICENSE)

**GresK es la plataforma de la música en directo de Barcelona.** La promotora lleva cada concierto de principio a fin en un solo sitio: fechas, artistas, contratos,
riders, correos, venta y cuentas. El público descubre artistas, compra su entrada, valora lo que ha visto y guarda su historia en directo.

Este repositorio es la API. La web está en [GresK-frontend](https://github.com/GresK-organitation/GresK-frontend).

| Producciones | Ficha de una producción |
|---|---|
| ![Lista de producciones con su etapa, ventas y lo que requiere atención](docs/images/producciones.webp) | ![Ficha de una producción en venta con sus etapas y el siguiente paso](docs/images/produccion.webp) |
| **Correo clasificado** | **Explora, para el público** |
| ![Bandeja de entrada con cada correo clasificado y vinculado a su producción](docs/images/emails.webp) | <img src="docs/images/explora.webp" alt="Pantalla Explora de la app con el artista del día" height="330"> |

<!-- [COMPLETAR] GIF o vídeo de un minuto: crear una producción, abrir la venta y validar una entrada. -->

## Arranque

Con [Docker](https://www.docker.com/products/docker-desktop) y Java 21:

```bash
cp .env.example .env
```

```bash
docker compose up -d
```

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

Los valores de ejemplo sirven para empezar. Flyway crea el esquema y carga unos datos de muestra.

- **Swagger:** http://localhost:8080/swagger-ui.html, con la API separada en público, fan, promotora y admin.
- **pgAdmin:** http://localhost:5050.
- **Con datos para enseñar:** [la demo](docs/deployment.md#la-demo), con un concierto llevado de principio a fin.
- **Un administrador:** rellena `ADMIN_EMAIL` y `ADMIN_PASSWORD` en `.env` antes de arrancar. Hace falta para aprobar promotoras.
- **Si el puerto 5432 está ocupado:** cambia `POSTGRES_PORT`.
- **Si tu base es anterior al 2026-12-24,** no arrancará: [qué hacer](docs/database.md#bases-creadas-antes-de-la-consolidación).

`docker compose down` para la base de datos; con `-v`, además, **borra los datos**.

## Stack

| | |
|---|---|
| Lenguaje y framework | Java 21, Spring Boot 3.5 (MVC, Security, Data JPA) |
| Datos | PostgreSQL 15, Flyway |
| Arquitectura | Monolito modular con Spring Modulith, hexagonal en cada módulo |
| Integraciones | OpenFeign, Resilience4j, Spring AI (Claude y Ollama) |
| Tests | JUnit 5, Testcontainers, WireMock, ArchUnit, JaCoCo |
| API | OpenAPI con springdoc |

## Documentación

**Para entenderlo en diez minutos:** [arquitectura](docs/architecture.md), [los 29 módulos](docs/modules.md) y [una funcionalidad de principio a fin](docs/features/compra-de-entrada.md).

| Documento | Qué cuenta |
|---|---|
| [`docs/architecture.md`](docs/architecture.md) | Contexto, contenedores, capas y un ejemplo real |
| [`docs/modules.md`](docs/modules.md) | Qué hace cada módulo, qué ofrece y a quién usa |
| [`docs/features/`](docs/features/README.md) | 25 funcionalidades con su diagrama, endpoints, reglas y errores |
| [`docs/domain-events.md`](docs/domain-events.md) | Eventos entre módulos y qué pasa si fallan |
| [`docs/scheduled-jobs.md`](docs/scheduled-jobs.md) | Lo que se ejecuta solo |
| [`docs/database.md`](docs/database.md) | Esquema, migraciones y datos de ejemplo |
| [`docs/security.md`](docs/security.md) | Sesiones, roles, endpoints públicos, límites e IA |
| [`docs/engineering/external-clients.md`](docs/engineering/external-clients.md) | Servicios externos: tiempos límite, reintentos y qué pasa si caen |
| [`docs/observability.md`](docs/observability.md) | Logs, errores, métricas y salud |
| [`docs/testing.md`](docs/testing.md) | Tipos de test, cómo ejecutarlos y cobertura |
| [`docs/deployment.md`](docs/deployment.md) | Entornos, variables, publicar, copias y volver atrás. También la demo |
| [`docs/adr/`](docs/adr/README.md) | Decisiones de arquitectura y su porqué |
| [`docs/engineering/`](docs/engineering/conventions.md) | Convenciones, [checklist de módulo](docs/engineering/module-checklist.md) y [plan de refactorización](docs/engineering/refactor-plan.md) |
| [`docs/engineering/final-review.md`](docs/engineering/final-review.md) | Revisión de la versión 0.1.0-mvp: métricas, comprobaciones, deuda y siguientes pasos |
| [`CHANGELOG.md`](CHANGELOG.md) | Qué ha cambiado en cada versión |

## Estructura

```
src/main/java/com/gresk/
├── modules/        29 módulos de negocio, cada uno con su README
│   └── ticket/     por ejemplo: api, domain, application, infrastructure
└── shared/         lo común: seguridad, errores, almacenamiento, clientes externos
src/main/resources/
├── application*.yml   configuración por perfil: dev y prod
└── db/                migraciones de Flyway y datos de ejemplo
src/test/java/com/gresk/
├── architecture/   reglas que vigilan el código y la documentación
├── modules/        tests de cada módulo
└── support/        base de los tests de integración y dobles
docs/               la documentación de arriba
scripts/            copias, demo, despliegue, trasladar una base antigua y smoke test
```

## Qué es de verdad y qué no, todavía

- **El pago es simulado:** no se cobra a nadie. Conectar una pasarela es escribir un adaptador.
- **La firma de contratos** es subir el PDF firmado o marcarla a mano. No hay proveedor de firma electrónica.
- **La logística de gira** solo tiene API: aún no hay pantallas.
- **No existen** recuperar la contraseña, verificar el email ni borrar la cuenta.

Lo que falta en cada módulo está al final de su README.

## Contribuir

[`CONTRIBUTING.md`](CONTRIBUTING.md) explica ramas, commits, cómo crear un módulo o una migración y qué se revisa. Antes de subir nada:

```bash
./mvnw -B verify
```

## Licencia

Propietaria. Todos los derechos reservados: ver [`LICENSE`](LICENSE).
