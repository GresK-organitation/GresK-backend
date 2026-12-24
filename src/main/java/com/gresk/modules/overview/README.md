# Módulo overview

Responsabilidad: que la promotora vea junto lo que en la aplicación está repartido por módulos.

## Funcionalidades

Para la promotora:

- El expediente de una producción: contratos, correos, pagos, rider, tareas, cartel y qué le falta para el siguiente paso.
- «Sin asignar»: los correos y contratos que aún no están en una producción ni marcados como generales.
- Buscar a la vez entre sus producciones, artistas, contratos y correos.
- A qué producción puede pertenecer un correo.
- Cómo fueron los conciertos que ha hecho con un artista: entradas, taquilla, caché y margen.

## Modelo de dominio

Es un **modelo de lectura**: no tiene datos propios ni agregados, y no cambia nada.

- **`ShowReadiness`**: qué falta para el siguiente estado. Solo avisa: `show` decide si se puede pasar. Una promotora puede confirmar por
  teléfono antes de firmar.
- **`ShowSuggestionScorer`**: puntúa de 0 a 100 cuánto encaja un correo con cada producción por los nombres que menciona, y dice por qué. La
  confianza alta exige dos señales distintas.
- `TourPerformance`: un concierto terminado. El margen es taquilla menos caché, solo si están en la misma moneda.
- `ShowOverview`, `UnassignedQueue` y `SearchResults`: lo que se devuelve.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `GetShowOverviewUseCase` | Promotora | El expediente | — |
| `GetUnassignedQueueUseCase` | Promotora | Lo que falta por asignar | — |
| `SearchPromoterDataUseCase` | Promotora | El buscador | — |
| `SuggestShowsForEmailUseCase` | Promotora | Producciones para un correo | — |
| `GetArtistTourHistoryUseCase` | Promotora | Los conciertos terminados de un artista con ella | — |

## API REST

Todo es para el rol `PROMOTER`. Lo de otra promotora responde 404.

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/shows/{showId}/overview` | `PROMOTER` | Expediente, con los 50 últimos correos y las 50 primeras tareas |
| GET | `/api/v1/unassigned` | `PROMOTER` | Los 100 últimos correos y contratos sin asignar, y cuántos hay |
| GET | `/api/v1/search?q=` | `PROMOTER` | Hasta 5 de cada; con menos de 2 letras, vacío |
| GET | `/api/v1/promoters/me/emails/{emailId}/suggested-shows` | `PROMOTER` | Hasta 3 producciones |
| GET | `/api/v1/artists/{artistId}/tour-history` | `PROMOTER` | Hasta 500 conciertos terminados |

## Integración con otros módulos

- **Usa** `ShowDirectoryApi`, `ContractDirectoryApi`, `EmailDirectoryApi`, `InstallmentApi` (`finance`), `RiderApi`, `AgendaApi`, `EventApi`,
  `ArtistApi` y, para el historial, `EventCatalogApi`, `TicketApi` y `ContractApi`. No hay ningún puerto de salida propio: las `api` ya lo son.
- No tiene `api`, y no publica ni escucha eventos.

## Persistencia

Ninguna. Cada módulo lee sus tablas y comprueba de quién es lo que devuelve.

## Adaptadores externos

Ninguno.

## Jobs programados

Ninguno.

## Tests

- Dominio: `ShowReadinessTest`, `ShowSuggestionScorerTest`. Casos de uso con las `api` simuladas: `OverviewServicesTest`. Web:
  `OverviewControllerTest`, que fija los nombres de los campos.
- Integración con PostgreSQL, y con ella las consultas de los demás módulos: `OverviewIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.overview.**'
```

## Decisiones y limitaciones conocidas

- **Lee por las `api` y no con SQL entre módulos.** Antes eran once consultas sobre nueve tablas ajenas: cualquier cambio en una de ellas podía romper el
  panel sin que nada avisara. A cambio, el expediente hace una consulta por módulo, nunca una por fila.
- **«Sin asignar» no va por páginas:** es una cola de trabajo y se vacía desde arriba. Los totales son los reales.
- **Las sugerencias miran las 200 producciones abiertas** con la fecha más lejana y los primeros 3.000 caracteres del correo.
- **El buscador no usa índices de texto:** recorre lo de la promotora. Con decenas de miles de correos habrá que ponerlos.
