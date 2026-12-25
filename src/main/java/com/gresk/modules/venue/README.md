# Módulo venue

Responsabilidad: el catálogo común de salas de conciertos y su ficha técnica, para que cada sala exista una sola vez.

## Funcionalidades

Para la promotora:

- Buscar una sala y, si no está, proponerla sin escribir la dirección a mano.
- Completar la ficha de la sala que ha propuesto hasta que Gresk la verifica.
- Guardar sus notas privadas de cada sala: contacto, comentarios y etiquetas.

Para el equipo de Gresk (admin):

- Revisar las salas pendientes, completar su ficha y verificarlas.
- Guardar el plan de evacuación y las licencias, que una promotora no puede tocar.

## Modelo de dominio

- **`Venue`** (agregado): nombre, dirección, coordenadas y ficha técnica. No tiene promotora propietaria.
  - `CapacityConfiguration`: una forma de montar la sala y su aforo. El código es único en la sala y no distingue mayúsculas.
  - `CurfewPolicy`: hora límite y ruido máximo. Sin días indicados, vale para todos.
  - `EvacuationPlan`, `MunicipalLicense` (una por tipo) y `LoadingDockSpec`.
- **`PromoterVenueProfile`** (agregado): las notas de una promotora sobre una sala. Como mucho una por pareja.
- **`VenueEditor`**: quién edita. El equipo de Gresk siempre puede; una promotora, solo la sala que propuso y mientras esté
  pendiente de verificar.

```mermaid
stateDiagram-v2
    [*] --> PENDING_VERIFICATION: la propone una promotora
    [*] --> VERIFIED: la da de alta Gresk
    PENDING_VERIFICATION --> VERIFIED: Gresk la revisa
```

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `RegisterVenueUseCase` | Promotora, admin | Da de alta una sala, o devuelve la que ya hay en ese sitio | — |
| `ListVenuesUseCase` | Promotora, admin | El catálogo por páginas | — |
| `SearchVenuesUseCase` | Promotora | Salas del catálogo y sitios de Google | — |
| `GetVenueUseCase` | Promotora, admin | La ficha de una sala | — |
| `AddCapacityConfigurationUseCase` | Quien pueda editarla | Añade un aforo | — |
| `UpdateCurfewPolicyUseCase` | Quien pueda editarla | Cambia la hora límite | — |
| `UpdateLoadingDockSpecUseCase` | Quien pueda editarla | Cambia la carga y descarga | — |
| `UpdateEvacuationPlanUseCase` | Admin | Cambia el plan de evacuación | — |
| `UpdateMunicipalLicenseUseCase` | Admin | Guarda una licencia | — |
| `VerifyVenueUseCase` | Admin | Verifica la ficha | — |
| `GetPromoterVenueProfileUseCase` | Promotora | Sus notas de una sala | — |
| `UpsertPromoterVenueProfileUseCase` | Promotora | Guarda sus notas | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/venues` | PROMOTER, ADMIN | Dar de alta |
| GET | `/api/v1/venues?q=&status=&page=&size=` | PROMOTER, ADMIN | Catálogo paginado |
| GET | `/api/v1/venues/search?q=` | PROMOTER | Sugerencias para el alta |
| GET | `/api/v1/venues/{id}` | PROMOTER, ADMIN | Ficha |
| GET | `/api/v1/venues/{id}/summary` | Con sesión | Nombre y dirección, también para fans |
| POST | `/api/v1/venues/{id}/capacity-configurations` | PROMOTER, ADMIN | Añadir aforo |
| PUT | `/api/v1/venues/{id}/curfew` | PROMOTER, ADMIN | Hora límite |
| PUT | `/api/v1/venues/{id}/loading-dock` | PROMOTER, ADMIN | Carga y descarga |
| PUT | `/api/v1/venues/{id}/evacuation-plan` | ADMIN | Evacuación |
| PUT | `/api/v1/venues/{id}/license` | ADMIN | Licencia |
| POST | `/api/v1/venues/{id}/verify` | ADMIN | Verificar |
| GET, PUT | `/api/v1/venues/{id}/profile` | PROMOTER | Mis notas |

Editar una sala sin permiso responde **403** `VENUE_NOT_EDITABLE`, no 404: el catálogo es común y no hay nada que ocultar.
Las notas de otra promotora sí responden 404.

## Integración con otros módulos

- **Ofrece** `VenueApi`: datos de una sala y sus aforos. La usan `show` (elegir sala y confirmar) y `event` (dirección del
  concierto). Los dos guardan una copia: cambiar la sala después no cambia lo ya confirmado.
- No usa la `api` de ningún otro módulo ni escucha eventos.

## Persistencia

`venues` y `promoter_venue_profiles` (V3). Aforos, licencias, días y etiquetas son columnas `jsonb`. Las
dos tablas tienen `version`: si dos cambios coinciden, el segundo recibe un 409. Un índice único impide dos salas con el
mismo id de Google.

## Adaptadores externos

- **Google Places**, para sugerir sitios. Clave en `GRESK_VENUE_GOOGLE_PLACES_API_KEY`. Sin clave, o si no responde, solo salen
  las salas del catálogo. Tiempos límite, reintento y circuit breaker en
  [`external-clients.md`](../../../../../../../docs/engineering/external-clients.md).

## Jobs programados

No tiene.

## Tests

- Dominio y casos de uso con los puertos en memoria: `VenueTest`, `VenueServicesTest`.
- Web y Google Places: `VenueControllersTest`, `GooglePlaceSearchAdapterTest`.
- Integración con PostgreSQL: `VenueCatalogIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.venue.**'
```

## Decisiones y limitaciones conocidas

- **Una sala dada de alta no se puede renombrar, desactivar ni borrar** desde la aplicación.
- **La licencia y la hora límite son informativas**: confirmar una producción solo exige que la sala esté verificada, no
  comprueba si la licencia cubre la fecha.
- **La búsqueda compara letra a letra**, con acentos: «Razzmatazz» sí, «Sidecár» no encuentra «Sidecar».
