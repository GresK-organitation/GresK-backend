# Módulo promoter

Responsabilidad: el perfil profesional de cada promotora y las cifras con las que abre su panel.

## Funcionalidades

Para la promotora:

- Ver y editar su perfil (nombre, dirección, descripción y géneros) y cambiar su logo.
- Ver su panel: ingresos, conciertos, asistentes, aforo vendido, valoración media y precio medio.
- Ver todos sus conciertos con las ventas de cada uno.
- Ver qué artistas piden los fans de su ciudad, o de otra («Bring them»).
- Encontrar rápido los últimos artistas que ha programado al crear un concierto.

## Modelo de dominio

- **`Promoter`** (agregado): comparte id con su cuenta. El email, el teléfono y la web se fijan al registrarse.
- **`PromoterStats`**, **`PromoterEvent`**, **`RecentArtist`**, **`CityDemandLead`** y **`CityDemandMilestone`**: lecturas, no se guardan. `PromoterEvent`
  calcula el precio de ahora y el porcentaje vendido; `CityDemandLead`, qué parte de los votos es de fans que ya han ido a
  ver al artista con entrada.

Que la cuenta esté aprobada lo decide `account`. Sin aprobar, o suspendida, el perfil y el panel responden 403
`PROMOTER_NOT_ACTIVE`.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `RegisterPromoterUseCase` | Registro | Crea el perfil de una cuenta nueva | — |
| `GetPromoterProfileUseCase` | Promotora | Su perfil | — |
| `UpdatePromoterProfileUseCase` | Promotora | Edita su perfil | — |
| `UpdatePromoterLogoUseCase` | Promotora | Cambia su logo | — |
| `GetPromoterDashboardUseCase` | Promotora | Perfil, cifras y demanda en su ciudad | — |
| `GetPromoterEventsUseCase` | Promotora | Sus conciertos con ventas | — |
| `GetRecentArtistsUseCase` | Promotora | Los diez últimos artistas que ha programado | — |
| `GetBringThemBoardUseCase` | Promotora | Los artistas más pedidos en una ciudad | — |
| `GetDemandMilestonesUseCase` | Promotora | Artistas que han llegado a 25, 50, 100 o 250 votos en su ciudad, y los suyos en cualquiera, en el último mes | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/promoters/me` | PROMOTER | Mi perfil |
| PUT | `/api/v1/promoters/me` | PROMOTER | Editar mi perfil |
| PATCH | `/api/v1/promoters/me/logo` | PROMOTER | Cambiar mi logo |
| GET | `/api/v1/promoters/me/dashboard` | PROMOTER | Mi panel |
| GET | `/api/v1/promoters/me/events` | PROMOTER | Mis conciertos con ventas |
| GET | `/api/v1/promoters/me/artists/recent` | PROMOTER | Artistas que he programado |
| GET | `/api/v1/promoters/me/bring-them/demand` | PROMOTER | Demanda de una ciudad |
| GET | `/api/v1/promoters/me/bring-them/milestones` | PROMOTER | Hitos de votos del último mes |

## Integración con otros módulos

- **Ofrece** `PromoterApi`: perfil resumido, existencia y `requireActive`, que exige la cuenta aprobada. La usan `agenda`,
  `event` y `tastemaker`. Los demás módulos solo guardan el `PromoterId`, que está en `shared`.
- **Usa** `AccountApi` de `account`, para el estado de la cuenta.
- **Lee** con SQL tablas de `event`, `ticket`, `review`, `show`, `artist` y `discovery`: ver «Decisiones».
- **Escucha** `PromoterRegisteredEvent` de `account`, síncrono y en la misma transacción:
  [`docs/domain-events.md`](../../../../../../../docs/domain-events.md).

## Persistencia

`promoters` y `promoter_genres` (V2). `promoters` tiene `version`: si dos cambios coinciden, el segundo recibe un 409.

## Adaptadores externos

- **Cloudinary**, para el logo. Si falla, responde 502 y el perfil no cambia.

## Jobs programados

No tiene.

## Tests

- Dominio y casos de uso con los puertos en memoria: `PromoterTest`, `PromoterReadModelsTest`, `PromoterServicesTest`.
- Web: `PromoterControllerTest`.
- Integración con PostgreSQL: `PromoterProfileIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.promoter.**'
```

## Decisiones y limitaciones conocidas

- **Las cifras se calculan con SQL sobre tablas de otros módulos**, en cuatro adaptadores `*QueryAdapter` que solo leen. Con
  las `api` habría que traer todas las entradas y reseñas para sumarlas aquí. A cambio, si uno de esos módulos cambia una
  columna, `PromoterProfileIT` falla.
- **Los conciertos salen sin paginar**: producciones y finanzas suman sobre la lista completa. Paginar exige antes mover esos
  totales al backend.
- **Los datos fiscales y la imagen de los contratos** (`promoter_company_profiles`) son del módulo `contract`, que es
  quien los edita y los usa.
- **El teléfono y la web no se pueden editar** ni salen en el perfil: se guardan al registrarse.
- **El logo anterior no se borra** de Cloudinary al cambiarlo.
- **La ciudad es texto libre.** Para la demanda se compara sin acentos ni mayúsculas, pero «BCN» no es «Barcelona».
