# Logística de gira

Quién va, cómo viaja, dónde duerme y a quién se llama. En la web: **Producir → Giras** (`/promoter/tours`), con el equipo en `/promoter/crew`.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant L as logistics
    participant A as artist
    participant B as booking
    P->>L: POST /logistics/tours
    L->>A: ArtistApi (¿es suyo?)
    P->>L: POST /logistics/travel-parties
    P->>L: POST /logistics/itineraries
    P->>L: POST /logistics/rooming-lists
    P->>L: POST /logistics/rooming-lists/{id}/generate-assignments
    L->>L: RoomingListGenerator (preferencias)
    P->>L: GET /logistics/rooming-lists/{id}/export.csv
    P->>L: GET /logistics/tours/{id}/tour-book/pdf
    L->>B: BookingApi (recinto y horarios)
    L->>A: ArtistTeamApi (documentos de los músicos)
    L-->>P: libro de gira, día a día
```

## Módulos

- [`logistics`](../../src/main/java/com/gresk/modules/logistics/README.md): giras, equipo, trayectos, hoteles y libro de gira.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): el artista y los documentos de sus músicos.
- [`booking`](../../src/main/java/com/gresk/modules/booking/README.md): el recinto y la hoja de ruta de cada fecha.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /logistics/tours` | Promotora | Crear una gira |
| `GET /logistics/tours` | Promotora | Mis giras |
| `GET /logistics/tours/{id}` | Promotora | Una gira |
| `PUT /logistics/tours/{id}` | Promotora | Cambiar el nombre, las fechas y las notas |
| `PUT /logistics/tours/{id}/legs` | Promotora | Sustituir las fechas de la gira |
| `PATCH /logistics/tours/{id}/status` | Promotora | Poner en marcha, terminar o cancelar una gira |
| `PUT /logistics/tours/{id}/reference-data` | Promotora | Sustituir los contactos de emergencia y los sitios de interés |
| `POST /logistics/crew-members` | Promotora | Dar de alta a alguien del equipo |
| `GET /logistics/crew-members` | Promotora | Mi equipo |
| `POST /logistics/travel-parties` | Promotora | Crear el grupo de viaje de una gira |
| `PUT /logistics/travel-parties/{id}/members` | Promotora | Sustituir a todo el grupo |
| `POST /logistics/itineraries` | Promotora | Crear el itinerario de una gira |
| `PUT /logistics/itineraries/{id}/segments` | Promotora | Sustituir todos los trayectos |
| `POST /logistics/rooming-lists` | Promotora | Añadir una estancia de hotel a una gira |
| `POST /logistics/rooming-lists/{id}/generate-assignments` | Promotora | Repartir las habitaciones |
| `PUT /logistics/rooming-lists/{id}/assignments` | Promotora | Repartir las habitaciones a mano |
| `GET /logistics/rooming-lists/{id}/export.csv` | Promotora | El reparto en CSV, para el hotel |
| `GET /logistics/tours/{id}/tour-book` | Promotora | El libro de gira |
| `GET /logistics/tours/{id}/tour-book/pdf` | Promotora | El libro de gira en PDF |

## Reglas

- **Estados de la gira:** `PLANNED` → `ACTIVE` → `COMPLETED`, o `CANCELLED` antes de terminar.
- **Un grupo y un itinerario por gira**, y nadie está dos veces en el grupo.
- **Habitaciones:** no se reparten más de las contratadas, nadie duerme en dos y no se pasa de la capacidad. Cambiar cuántas hay vacía el reparto.
- **Las necesidades de cada persona** (dieta, movilidad, medicación) se borran 30 días después de acabar la gira.
- **El libro de gira** se compone en cada consulta y avisa de los documentos que caducan antes de que acabe la gira.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `INSUFFICIENT_ROOM_ALLOTMENT` | 422 | No hay habitaciones para el reparto |
| `TRAVEL_PARTY_ALREADY_EXISTS` | 409 | La gira ya tiene grupo |
| `ITINERARY_ALREADY_EXISTS` | 409 | La gira ya tiene itinerario |
| `INVALID_ROOMING_LIST` | 422 | Alguien repetido o una habitación con demasiada gente |
| `INVALID_TOUR` | 422 | Las fechas o el estado no lo permiten |
| `TOUR_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- El reparto automático va por orden y no busca la mejor combinación. Se puede corregir a mano.
- El libro de gira solo trae los días con concierto: un viaje o un hotel de un día libre no sale.
- En el PDF, los viajes no llevan la hora y algunos nombres salen con su código en inglés (`GROUND_TRANSPORT`, `NATIONAL_ID`).
- No se puede borrar una gira ni un hotel, ni volver a dar de alta a alguien del equipo.
