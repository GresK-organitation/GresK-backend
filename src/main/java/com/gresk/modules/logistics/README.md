# Módulo logistics

Responsabilidad: que una gira salga bien por el camino: quién va, cómo viaja, dónde duerme y a quién se llama si algo falla.

## Funcionalidades

Para la promotora:

- Crear giras de un artista con sus fechas, ponerlas en marcha, terminarlas o cancelarlas.
- Apuntar contactos de emergencia y sitios útiles (restaurantes, farmacias, hospitales).
- Llevar su equipo (tour manager, técnicos, chóferes) con los documentos para viajar.
- Decir quién va a cada gira, con sus necesidades y con quién quiere o no quiere dormir.
- Apuntar vuelos, trenes y traslados, y quién va en cada uno.
- Contratar hoteles, repartir las habitaciones solas o a mano y mandar el reparto al hotel en CSV.
- Ver o descargar en PDF el libro de gira: todo lo anterior día a día, con los documentos que caducan antes de que acabe.

En la web, `/promoter/tours` y `/promoter/crew`.

## Modelo de dominio

- **`Tour`** (agregado): sus fechas (`TourLeg`, una por reserva), contactos y sitios. Va de `PLANNED` a `ACTIVE` y a `COMPLETED`; antes
  de terminar se puede cancelar. Cerrada, ya no se cambian su nombre ni sus fechas de inicio y fin.
- **`TravelParty`** (agregado): quién va. Una por gira, y nadie está dos veces. Un `TravelPartyMember` es un músico del artista o alguien
  del equipo; su `id` dentro del grupo es el que usan los trayectos y las habitaciones.
- **`Itinerary`** (agregado): los trayectos, por hora de salida. Uno por gira.
- **`RoomingList`** (agregado): una estancia de hotel. No se reparten más habitaciones de las contratadas, nadie duerme en dos y en
  ninguna hay más gente de la que cabe. Si cambia cuántas habitaciones hay, el reparto se vacía.
- **`CrewMember`** (agregado): alguien del equipo de la promotora, con un documento de cada tipo como mucho.
- **`RoomingListGenerator`** (servicio): reparte las habitaciones según las preferencias.
- **`TourBook`**: el libro de gira. Se compone en cada consulta y no se guarda.

## Casos de uso

Todos son de la promotora, menos el del job, y ninguno publica eventos.

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateTourUseCase`, `GetTourUseCase`, `ListToursUseCase` | Promotora | Alta y consulta de giras | — |
| `UpdateTourDetailsUseCase`, `UpdateTourLegsUseCase`, `UpdateTourReferenceDataUseCase` | Promotora | Cambia los datos, las fechas, y los contactos y sitios | — |
| `ChangeTourStatusUseCase` | Promotora | Pone en marcha, termina o cancela | — |
| `GenerateTourBookUseCase`, `GenerateTourBookPdfUseCase` | Promotora | Libro de gira | — |
| `CreateTravelPartyUseCase`, `GetTravelPartyByTourUseCase`, `UpdateTravelPartyMembersUseCase` | Promotora | Grupo de viaje | — |
| `PurgeTravelNeedsUseCase` | Job | Borra las necesidades de los viajeros 30 días después de la gira | — |
| `CreateItineraryUseCase`, `GetItineraryByTourUseCase`, `UpdateItinerarySegmentsUseCase` | Promotora | Trayectos | — |
| `CreateRoomingListUseCase`, `GetRoomingListUseCase`, `ListRoomingListsByTourUseCase`, `UpdateRoomingListUseCase` | Promotora | Estancias de hotel | — |
| `GenerateRoomAssignmentsUseCase`, `UpdateRoomAssignmentsUseCase`, `ExportRoomingListUseCase` | Promotora | Reparto de habitaciones | — |
| `CreateCrewMemberUseCase`, `GetCrewMemberUseCase`, `ListCrewMembersUseCase`, `UpdateCrewMemberUseCase`, `DeactivateCrewMemberUseCase` | Promotora | Equipo | — |

## API REST

Todo cuelga de `/api/v1/logistics` y es para el rol `PROMOTER`. Lo de otra promotora responde 404.

| Método | Ruta | Descripción |
|---|---|---|
| POST, GET | `/tours` | Crear; listado paginado, con filtro `status` |
| GET, PUT | `/tours/{id}` | Ver; cambiar nombre, fechas y notas |
| PUT | `/tours/{id}/legs`, `/tours/{id}/reference-data` | Sustituir las fechas; los contactos y sitios |
| PATCH | `/tours/{id}/status` | Cambiar de estado |
| GET | `/tours/{id}/tour-book`, `/tours/{id}/tour-book/pdf` | Libro de gira |
| POST | `/travel-parties`, `/itineraries` | Crear el de una gira; si ya tiene, 409 |
| GET | `/travel-parties/by-tour/{tourId}`, `/itineraries/by-tour/{tourId}` | El de una gira |
| PUT | `/travel-parties/{id}/members`, `/itineraries/{id}/segments` | Sustituir a todos |
| POST | `/rooming-lists` | Añadir una estancia |
| GET | `/rooming-lists/by-tour/{tourId}` | Las de una gira, paginadas |
| GET, PUT | `/rooming-lists/{id}` | Ver; cambiar hotel, noches y habitaciones |
| POST | `/rooming-lists/{id}/generate-assignments` | Repartir según las preferencias |
| PUT | `/rooming-lists/{id}/assignments` | Repartir a mano |
| GET | `/rooming-lists/{id}/export.csv` | El reparto para el hotel |
| POST, GET | `/crew-members` | Alta; listado paginado, con filtro `activeOnly` |
| GET, PUT | `/crew-members/{id}` | Ver; cambiar datos y renovar documentos |
| POST | `/crew-members/{id}/deactivate` | Dar de baja |

## Integración con otros módulos

- **Usa** `ArtistApi` para comprobar de quién es el artista, `ArtistTeamApi` para los documentos de los músicos y `BookingApi` para el
  recinto y los horarios de cada fecha. Las tres respuestas están acotadas a la promotora.
- No tiene `api`: ningún módulo lo usa. No publica ni escucha eventos.

## Persistencia

`tours`, `tour_legs`, `tour_emergency_contacts`, `tour_points_of_interest`, `travel_parties`, `travel_party_members`,
`travel_party_member_needs`, `travel_party_member_do_not_share`, `crew_members` y `crew_member_document`; `itineraries`,
`itinerary_segments`, `itinerary_segment_travelers`, `rooming_lists`, `rooming_list_allotments`, `room_assignments` y
`room_assignment_occupants` (V7). Los cinco agregados tienen `version` y las filas hijas guardan su orden.

## Adaptadores externos

`TourBookPdfRenderer` (Flying Saucer). `TourBookHtml` escribe la página y escapa todo lo que viene de la promotora.

## Jobs programados

`purge-travel-needs`, cada día a las 4:30: borra las necesidades de los viajeros 30 días después de acabar la gira.

## Tests

- Dominio y reparto de habitaciones: `TourTest`, `TravelPlanTest`, `RoomingListTest`, `RoomingListGeneratorTest`.
- Casos de uso con los puertos en memoria: `TourServicesTest`, `TravelServicesTest`, `TourBookServicesTest`.
- Web, CSV y PDF: `LogisticsControllersTest`, `RoomingListWebMapperTest`, `TourBookPdfRendererTest`.
- Integración con PostgreSQL: `LogisticsLifecycleIT`, con recursos ajenos y peticiones a la vez.

```bash
./mvnw test -Dtest='com.gresk.modules.logistics.**'
```

## Decisiones y limitaciones conocidas

- **El reparto automático no busca la mejor combinación.** Va por orden, y puede decir que no hay sitio cuando otra combinación cabría o
  cuando a alguien solo le queda una doble para él. En ese caso se reparte a mano.
- **La reserva de una fecha no se comprueba al guardarla.** Si no existe o es de otra promotora, el libro usa el recinto escrito en la gira.
- **Quitar a alguien del grupo** no lo quita de los trayectos ni de las habitaciones: sale su id en lugar de su nombre. La web lo saca antes de ellos.
- **Las fechas, el grupo, los trayectos y los hoteles** se pueden cambiar aunque la gira esté cerrada.
- **Las necesidades pueden ser datos de salud** (medicación, movilidad). Solo las ve la promotora, no salen en el libro de gira y se
  borran a los 30 días de acabar la gira. Las que se añadan después se borran esa misma noche.
