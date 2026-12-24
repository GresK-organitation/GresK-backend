# Arquitectura

GresK es un **monolito modular**: un solo servicio Spring Boot con una base de datos PostgreSQL, dividido en 29 módulos de negocio. Cada módulo es una
**arquitectura hexagonal** completa y solo se ve con los demás por una puerta declarada. La web es una aplicación Next.js aparte que habla con él por HTTP.

- Qué hace cada módulo y quién usa a quién: [`modules.md`](modules.md).
- Cómo funciona cada cosa de principio a fin: [`features/`](features/README.md).
- Por qué es así: [`adr/`](adr/README.md).

## Contexto (C4, nivel 1)

Quién usa GresK y con qué servicios habla.

```mermaid
C4Context
    title GresK y su entorno
    Person(fan, "Fan", "Descubre artistas, compra entradas y valora conciertos")
    Person(promoter, "Promotora", "Produce conciertos: fechas, papeles, venta y cuentas")
    Person(admin, "Admin", "Aprueba promotoras, recintos y medios")
    System(gresk, "GresK", "App para fans y CRM para promotoras")
    System_Ext(gmail, "Gmail y Pub/Sub", "Correo de la promotora")
    System_Ext(cal, "Google Calendar y Outlook", "Calendario de la promotora")
    System_Ext(ai, "Anthropic y Ollama", "Clasifican correos y redactan borradores")
    System_Ext(music, "Spotify, Bandsintown y MusicBrainz", "Datos de artistas")
    System_Ext(media, "Cloudinary y S3", "Imágenes, vídeos y documentos")
    System_Ext(smtp, "SMTP", "Avisos y recordatorios")
    System_Ext(pay, "Pasarela de pago", "Hoy simulada, dentro de GresK")
    Rel(fan, gresk, "Usa", "HTTPS")
    Rel(promoter, gresk, "Usa", "HTTPS")
    Rel(admin, gresk, "Administra", "HTTPS")
    Rel(gresk, gmail, "Lee y envía")
    Rel(gresk, cal, "Sincroniza")
    Rel(gresk, ai, "Consulta")
    Rel(gresk, music, "Consulta")
    Rel(gresk, media, "Guarda")
    Rel(gresk, smtp, "Envía")
    Rel(gresk, pay, "Cobra")
```

| Servicio | Lo usa | Para qué | Si falla o no está configurado |
|---|---|---|---|
| Gmail y Pub/Sub | `email` | Leer la bandeja de la promotora y enviar en su nombre | Se reintenta a los 15 minutos |
| Google Calendar, Outlook | `agenda` | Sincronizar la agenda en los dos sentidos | La cuenta queda en error y se reintenta |
| Anthropic (Claude) | `email` | Clasificar correos dudosos, sacar datos y resumir | El correo se ve con lo que digan las reglas |
| Ollama | `email` | Clasificar con un modelo local, sin coste | Se pasa a Claude |
| Spotify | `artist`, `user`, `discovery` | Buscar artistas, su popularidad y canciones | Sin sugerencias ni canciones |
| Bandsintown | `artist` | Seguidores | Ese día no se mide |
| MusicBrainz | `discovery` | País, ciudad y año de un artista | Se intenta el mes siguiente |
| Google Places | `venue` | Sugerir recintos | Solo salen los del catálogo |
| Cloudinary | `shared` | Imágenes y vídeos | La subida da error |
| S3 o compatible | `shared` | Contratos firmados, facturas y adjuntos | La subida da error |
| ClamAV | `email` | Antivirus de los ficheros | No se dan por buenos |
| SMTP | `shared` | Avisos y recordatorios | Los recordatorios se reintentan hasta una hora |
| Medios (RSS y Atom) | `trends` | Crónicas | Se vuelve a leer a los 30 minutos |
| Pasarela de pago | `ticket` | Cobrar entradas | **Es simulada:** `FakePaymentGateway` acepta siempre y no llama a nadie |

Tiempos límite, reintentos y circuit breakers: [`external-clients.md`](engineering/external-clients.md).

## Contenedores (C4, nivel 2)

```mermaid
C4Container
    title Contenedores de GresK
    Person(user, "Fan, promotora o admin")
    System_Boundary(gresk, "GresK") {
        Container(web, "Frontend", "Next.js 16, React 19", "Landing, app de fans y CRM")
        Container(api, "Backend", "Java 21, Spring Boot 3.4", "API REST, jobs y eventos. 29 módulos")
        ContainerDb(db, "Base de datos", "PostgreSQL 15", "127 tablas, creadas por Flyway")
    }
    System_Ext(ext, "Servicios externos", "Los de la tabla anterior")
    Rel(user, web, "Navega", "HTTPS")
    Rel(user, api, "El navegador llama a la API", "JSON, JWT")
    Rel(web, api, "Páginas públicas pintadas en el servidor", "JSON")
    Rel(api, db, "Lee y escribe", "JDBC")
    Rel(api, ext, "Llama", "HTTPS, SMTP")
    Rel(ext, api, "Avisos de Gmail y calendarios", "Webhooks")
```

- **El navegador llama directamente a la API.** El servidor de Next solo la llama para las páginas públicas (landing, tendencias y enlaces compartidos).
- **Sesión:** access token de 15 minutos en memoria y refresh token en una cookie `HttpOnly` ([`security.md`](security.md)).
- **No hay cola ni caché externas.** Los eventos pendientes se guardan en PostgreSQL ([ADR-007](adr/ADR-007-registro-de-eventos.md)) y los jobs se reparten entre
  instancias con ShedLock. Las cachés, los límites de peticiones y los permisos de OAuth a medias están en la memoria de cada instancia.

## Dentro de un módulo

```mermaid
flowchart LR
    subgraph infra1["infrastructure (entrada)"]
        web["web<br/>controllers"]
        ev["event<br/>listeners"]
        sch["scheduling<br/>jobs"]
    end
    subgraph app["application"]
        pin["port/in<br/>*UseCase"]
        uc["usecase<br/>*Service"]
    end
    subgraph dom["domain"]
        model["model<br/>agregados y value objects"]
        pout["port/out<br/>*Repository, *Gateway, *Port"]
    end
    subgraph infra2["infrastructure (salida)"]
        per["persistence<br/>JPA"]
        ad["adapter<br/>servicios externos"]
    end
    web --> pin
    ev --> pin
    sch --> pin
    uc -. implementa .-> pin
    uc --> model
    uc --> pout
    per -. implementa .-> pout
    ad -. implementa .-> pout
```

| Capa | Qué contiene | De qué puede depender |
|---|---|---|
| `domain` | Reglas de negocio en Java puro, y los puertos de lo que necesitan de fuera | De nada más que `shared.domain` |
| `application` | Casos de uso: ordenan los pasos y abren las transacciones | De `domain` y de la `api` de otros módulos |
| `infrastructure` | Controllers, JPA, clientes externos, listeners y jobs | De `application` y `domain` |
| `api` | Lo que el módulo ofrece a los demás: interfaces, vistas y eventos | De `shared` |

## Un ejemplo real: comprar una entrada

`POST /api/v1/tickets`, desde que llega la petición hasta PostgreSQL. El flujo completo, con sus errores, está en [Compra de entrada](features/compra-de-entrada.md).

```mermaid
sequenceDiagram
    participant H as HTTP
    participant C as TicketController
    participant U as PurchaseTicketService
    participant R as TicketReservationService
    participant E as EventTicketingApi (event)
    participant D as Ticket (dominio)
    participant P as TicketRepository (puerto)
    participant A as TicketPersistenceAdapter
    participant G as PaymentGateway (puerto)
    H->>C: POST /api/v1/tickets
    C->>U: PurchaseTicketUseCase.execute(command)
    U->>R: reserve (transacción 1)
    R->>E: reserveSeat
    R->>D: Ticket.reserve
    R->>P: save
    P->>A: lo implementa
    U->>G: charge, sin transacción
    U->>R: confirm (transacción 2)
    R->>D: confirmPayment
    R--)R: publica TicketPurchasedEvent
    U-->>C: PurchasedTicket
    C-->>H: 201 y Location
```

| Paso | Clase | Capa | Qué hace |
|---|---|---|---|
| 1. Petición | [`PurchaseTicketRequest`](../src/main/java/com/gresk/modules/ticket/infrastructure/web/dto/PurchaseTicketRequest.java) | `infrastructure/web` | Valida el formato. Quién compra sale del token, no del cuerpo |
| 2. Controller | [`TicketController`](../src/main/java/com/gresk/modules/ticket/infrastructure/web/TicketController.java) | `infrastructure/web` | Exige sesión, traduce a un comando y llama al caso de uso. Sin lógica |
| 3. Puerto de entrada | [`PurchaseTicketUseCase`](../src/main/java/com/gresk/modules/ticket/application/port/in/PurchaseTicketUseCase.java) | `application` | La interfaz que conoce el controller |
| 4. Caso de uso | [`PurchaseTicketService`](../src/main/java/com/gresk/modules/ticket/application/usecase/PurchaseTicketService.java) | `application` | Reservar, cobrar y confirmar. No es `@Transactional`, para no retener una conexión mientras se cobra |
| 5. Otro módulo | [`EventTicketingApi`](../src/main/java/com/gresk/modules/event/api/EventTicketingApi.java) | `api` de `event` | Ocupa la plaza en la misma transacción que la reserva |
| 6. Dominio | [`Ticket`](../src/main/java/com/gresk/modules/ticket/domain/model/Ticket.java) | `domain` | Decide qué cambios de estado valen |
| 7. Puertos de salida | [`TicketRepository`](../src/main/java/com/gresk/modules/ticket/domain/port/out/TicketRepository.java), [`PaymentGateway`](../src/main/java/com/gresk/modules/ticket/domain/port/out/PaymentGateway.java) | `domain` | Lo que el dominio necesita, sin decir cómo |
| 8. Adaptadores | [`TicketPersistenceAdapter`](../src/main/java/com/gresk/modules/ticket/infrastructure/persistence/adapter/TicketPersistenceAdapter.java), [`FakePaymentGateway`](../src/main/java/com/gresk/modules/ticket/infrastructure/adapter/payment/FakePaymentGateway.java) | `infrastructure` | JPA y PostgreSQL; la pasarela |

Conectar una pasarela real es escribir otro `PaymentGateway`: el caso de uso y el dominio no cambian.

## Entre módulos

- **Para leer o pedir algo ahora:** una llamada a la interfaz `*Api` del otro módulo, en el mismo proceso.
- **Para que pase algo después:** un evento. Se escucha tras confirmar la transacción, en segundo plano, y se reintenta si falla ([`domain-events.md`](domain-events.md)).
- **Si haría falta un ciclo:** quien necesita el dato declara un `*Provider` en su `api` y el otro lo implementa.

## Reglas y cómo se comprueban

No dependen de la buena voluntad: el build falla si se incumplen.

| Regla | Quién la comprueba |
|---|---|
| `domain` no conoce Spring, JPA ni las otras capas; `application` no conoce `infrastructure` | `ArchitectureTest` (ArchUnit) |
| Un módulo solo usa la `api` de otro, y `shared` no usa ninguno | `ArchitectureTest` |
| Los controllers no tocan repositorios ni entidades; los errores web se traducen en un solo sitio | `ArchitectureTest` |
| Cada módulo usa solo los que declara en su `package-info.java`, sin ciclos, y los diagramas están al día | `ModulithTest` (Spring Modulith) |
| Solo las consultas registradas leen tablas de otro módulo, y ninguna escribe en ellas | `CrossModuleSqlTest` |
| Los eventos siguen un mismo estilo y están documentados | `DomainEventsTest` |
| Cada job tiene su bloqueo y su fila en la documentación | `ScheduledJobsTest` |
| Cada endpoint declara su rol o está en la lista de públicos | `EndpointSecurityInventoryTest` |
| El esquema cumple las normas de nombres, índices y tipos | `DatabaseSchemaIT` |
| El contrato OpenAPI está completo y sus ejemplos valen | `OpenApiIT` |
| Las rutas, los códigos y los enlaces de la documentación existen | `DocumentationTest` |

Las reglas de código, con el detalle de cada capa, están en [`conventions.md`](engineering/conventions.md).
