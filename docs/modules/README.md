# Módulos

El backend son 29 módulos en `com.gresk.modules` y una base común, `com.gresk.shared`. Qué hace cada uno está en su `README.md`.

- **[`graph.md`](graph.md)**: el grafo de dependencias, por capas y módulo a módulo. GitHub lo dibuja.
- **`components.puml`** y **`module-*.puml`**: los mismos datos en PlantUML con C4, el sistema entero y cada módulo con lo que usa. Se abren con la extensión
  de PlantUML del editor.

Todo menos este fichero lo genera `ModulithTest`, que falla si no está al día:

```bash
./mvnw test -Dtest=ModulithTest -Dgresk.docs.update=true
```

## Reglas

- Un módulo solo usa de otro su `api` y sus eventos (`api.event`). Lo comprueban ArchUnit y Spring Modulith, sin excepciones.
- Cada módulo declara en su `package-info.java` qué `api` puede usar. Usar otra rompe el build hasta que se declara.
- **No hay ciclos.** Si A ya usa a B y B necesita algo de A, hay dos salidas:
  - **Un evento**, si es un efecto: B publica y A escucha.
  - **Un `*Provider`**, si es un dato: B declara en su `api` la interfaz de lo que necesita y A la implementa. Hoy son `finance.api.ProductionCostProvider`,
    que implementa `expense`, `ticket.api.EarlyAccessProvider`, que implementa `passport`, y `rider.api.PromoterLogoProvider`, que implementa `contract`.
- `shared` no usa ningún módulo.

## SQL que lee tablas de otros módulos

Hay consultas que cruzan muchas filas de varios módulos: clasificaciones, búsquedas y cifras de un panel. Hacerlas llamando a las `api` sería traer miles de
filas para contarlas. Se admiten con tres condiciones: solo leen, están en un adaptador de persistencia y figuran en `CrossModuleSqlTest`, que falla con una
nueva o con cualquier escritura.

**ArchUnit y Spring Modulith no ven estas dependencias, y no aparecen en el grafo.** Quien cambie una de esas tablas tiene que mirar esta lista.

| Módulo | Dónde | Lee tablas de | Para qué |
|---|---|---|---|
| `artist` | `ArtistSummaryPersistenceAdapter` | `booking`, `contract`, `event` | El listado de artistas, con sus reservas, contratos y conciertos |
| `discovery` | `ArtistSearchPersistenceAdapter`, `CommunitySignalsPersistenceAdapter`, `DiscoveryAttendancePersistenceAdapter`, `NearbyEventPersistenceAdapter` | `artist`, `event`, `journal`, `passport`, `review` | Buscar y ordenar artistas y conciertos cercanos |
| `musicdna` | `MusicDnaSignalsPersistenceAdapter` | `event`, `journal`, `review`, `user` | Las señales con las que se calcula el ADN musical |
| `passport` | `EarlyDiscoveryAdapter` | `discovery`, `event` | La insignia de haber descubierto a un artista antes de verlo |
| `promoter` | `CityDemandQueryAdapter`, `PromoterEventsQueryAdapter`, `PromoterStatsQueryAdapter`, `RecentArtistsQueryAdapter` | `artist`, `discovery`, `event`, `review`, `show`, `ticket` | Las cifras del panel de la promotora |
| `quotation` | `SupplierUsageQueryAdapter` | `event` | En qué conciertos se ha presupuestado cada proveedor |
| `review` | `ReviewRatingsQueryAdapter` | `event` | La nota media de un artista en todos sus conciertos |
| `trends` | `TrendsQueryAdapter` | `artist`, `event`, `review`, `ticket` | Las clasificaciones |
