# Plan de refactorización de GresK

Estado de las 23 fases y de cada módulo frente a [`module-checklist.md`](module-checklist.md).
Las normas están en [`conventions.md`](conventions.md). Se actualiza al cerrar cada fase.

## Fases

| Fase | Nombre | Estado | Fecha | Commits |
|---|---|---|---|---|
| 1 | Higiene de repos, configuración y normas del proyecto | Hecha | 2026-12-21 | Ver «Fase 1» |
| 2 | Fase 2 (por definir) | Pendiente | — | — |
| 3 | Fase 3 (por definir) | Pendiente | — | — |
| 4 | Fase 4 (por definir) | Pendiente | — | — |
| 5 | Fase 5 (por definir) | Pendiente | — | — |
| 6 | Fase 6 (por definir) | Pendiente | — | — |
| 7 | Fase 7 (por definir) | Pendiente | — | — |
| 8 | Fase 8 (por definir) | Pendiente | — | — |
| 9 | Fase 9 (por definir) | Pendiente | — | — |
| 10 | Fase 10 (por definir) | Pendiente | — | — |
| 11 | Fase 11 (por definir) | Pendiente | — | — |
| 12 | Fase 12 (por definir) | Pendiente | — | — |
| 13 | Fase 13 (por definir) | Pendiente | — | — |
| 14 | Fase 14 (por definir) | Pendiente | — | — |
| 15 | Fase 15 (por definir) | Pendiente | — | — |
| 16 | Fase 16 (por definir) | Pendiente | — | — |
| 17 | Fase 17 (por definir) | Pendiente | — | — |
| 18 | Fase 18 (por definir) | Pendiente | — | — |
| 19 | Fase 19 (por definir) | Pendiente | — | — |
| 20 | Fase 20 (por definir) | Pendiente | — | — |
| 21 | Fase 21 (por definir) | Pendiente | — | — |
| 22 | Fase 22 (por definir) | Pendiente | — | — |
| 23 | Fase 23 (por definir) | Pendiente | — | — |

## Fase 1

Commits principales:

| Repositorio | Commit | Qué hace |
|---|---|---|
| backend | `55697c8` | Normas, checklist, este plan y ADR-001, 002, 003 y 006 |
| backend | `49c98c7` | Limpieza del repo, plantilla de PR, smoke test en `scripts/` |
| backend | `3ee1f39` | Migración V89: tipos de columna iguales que las entidades; horas locales sin conversión |
| backend | `6d67691` | Perfiles dev, test y prod, CORS por variable y `.env.example` |
| backend | `fbd9adc` | `docker-compose.yml` y `Dockerfile` |
| frontend | `b8680f1`, `5c618ec`, `e571129`, `557712c`, `ae2fb8f` | npm único, una configuración de Next, Docker standalone, normas y limpieza de IDE |

Pendientes que deja la fase (sin fase asignada todavía):

- **Pago simulado en producción:** `MockPaymentAdapter` (perfil `prod`) da por buenos todos los pagos.
- **Datos de ejemplo:** `V9__createSeed.sql` los inserta en todos los entornos, producción incluida.
- **CORS:** `SecurityConfig` sigue aceptando `https://*.vercel.app` además de `GRESK_CORS_ALLOWED_ORIGINS`.
  Quitar el comodín exige configurar antes la variable en producción.
- **Esquema de desarrollo:** `ddl-auto: update` amplió longitudes de texto y precisiones numéricas en bases de datos
  locales ya existentes. Hibernate no lo comprueba; se iguala recreando la base local.
- **Salud:** `/actuator/health` da 503 si el SMTP no responde. Para comprobaciones externas, usar `/actuator/health/liveness`.
- **Smoke test:** 13 de 90 comprobaciones apuntan a rutas o flujos antiguos (detalle en su cabecera).
- **Frontend:** `npm run lint` (39 errores) y `npm run typecheck` (componentes de `components/ui` sin sus dependencias)
  ya fallaban antes de la fase. `ignoreBuildErrors` se quita en la Fase 19.
- **CI:** no hay GitHub Actions en ninguno de los dos repositorios.

## Módulos

Bloques de la checklist: **A** estructura · **B** arquitectura hexagonal · **C** fronteras · **D** persistencia · **E** API REST ·
**F** errores · **G** seguridad · **H** eventos y jobs · **I** tests · **J** documentación.

☐ pendiente · ◐ en curso · ☑ hecho

| Módulo | A | B | C | D | E | F | G | H | I | J |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| `account` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `agenda` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `artist` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `booking` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `contract` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `curation` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `discovery` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `email` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `event` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `expense` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `finance` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `journal` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `logistics` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `musicdna` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `overview` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `passport` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `promoter` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `quotation` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `review` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `rider` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `setlist` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `show` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `social` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `supplier` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `tastemaker` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `tendencias` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `ticket` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `user` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| `venue` | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |

El plan partía de 28 módulos; con `expense` (gastos y cierre de producción, añadido en diciembre de 2026) son 29.
