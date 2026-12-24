# Convenciones de código de GresK (backend)
## Estructura de un módulo
```
com.gresk.modules.<modulo>
  api/                     API pública para otros módulos: interfaces *Api, records *View, eventos *Event
  domain/
    model/                 agregados, entidades de dominio y value objects (Java puro)
    service/               servicios de dominio sin estado (Java puro, sin anotaciones Spring)
    port/out/              puertos de salida: repositorios y gateways
    exception/             excepciones de dominio (extienden DomainException)
  application/
    port/in/               casos de uso como interfaces: <Verbo><Cosa>UseCase
    usecase/               implementaciones: <Verbo><Cosa>Service (@Service, @Transactional)
    command/ y query/      records de entrada
    dto/                   records de salida de la aplicación
  infrastructure/
    web/                   controllers, dto/ (*Request, *Response) y mapper/ (estructura ya usada por la mayoría de módulos)
    persistence/
      entity/              *Entity (JPA)
      repository/          *JpaRepository (Spring Data)
      mapper/              *EntityMapper (entidad <-> dominio)
      adapter/             *PersistenceAdapter (implementa el puerto de salida)
    adapter/<tecnologia>/  adaptadores externos (gmail, cloudinary, pdf, spotify...)
    event/                 listeners de eventos de otros módulos
    scheduling/            jobs @Scheduled
    metrics/               contadores de negocio (docs/observability.md)
    config/                @Configuration del módulo (registra los servicios de dominio como beans)
```
Cada módulo tiene un `package-info.java` con `@ApplicationModule` y las `api` de otros que puede usar; `api` y `api/event` llevan otro con `@NamedInterface`.
## Reglas de dependencia (verificadas con ArchUnit y Spring Modulith, sin excepciones)
- `domain` solo depende de `java.*`, de `com.gresk.shared.domain` y de su propio módulo. Sin Spring ni JPA. Lombok solo `@Getter`, `@EqualsAndHashCode`, `@ToString` y `@RequiredArgsConstructor`; mejor records para value objects.
- `application` depende de `domain` y de los paquetes `api` de otros módulos. Nunca de `infrastructure` (propia o ajena).
- `infrastructure` depende de `application` y `domain` de su módulo. Nunca de la `infrastructure` de otro módulo.
- Un módulo solo usa de otro su paquete `api`: llamada síncrona a una interfaz `*Api` para leer, o evento de dominio para provocar efectos.
- Sin ciclos entre módulos. Si B necesita un dato de A y A ya usa a B, B declara en su `api` una interfaz `*Provider` y A la implementa. Si es un efecto, un evento.
- Leer con SQL tablas de otro módulo solo se admite en consultas que cruzan muchas filas, de solo lectura y registradas en `CrossModuleSqlTest` ([`docs/modules`](../modules/README.md)).
- Los identificadores que cruzan módulos (`UserId`, `PromoterId`, `EventId`, `ArtistId`, `VenueId`, `TicketId`) viven en `com.gresk.shared.domain.id`.
- `com.gresk.shared.domain`: shared kernel mínimo (ids, value objects comunes, `DomainException` y subclases, `PageQuery`/`PageResult`, `FileUpload`). `com.gresk.shared.infrastructure`: plataforma técnica (seguridad, errores web, almacenamiento, clientes externos compartidos, configuración, scheduling).
## Nombres
- Casos de uso: interfaz `CreateEventUseCase` en `application/port/in`; implementación `CreateEventService` en `application/usecase`. Entradas `CreateEventCommand` y `GetEventQuery` (records).
- Puertos de salida: `EventRepository` para persistencia, `PaymentGateway` para pasarelas, `*Port` para el resto.
- Web: `EventController`, `CreateEventRequest`, `EventResponse`, `EventWebMapper`.
- Persistencia: `EventEntity`, `EventJpaRepository`, `EventPersistenceAdapter`, `EventEntityMapper`, cada uno en su subcarpeta (`entity`, `repository`, `adapter`, `mapper`).
- Excepciones: `EventNotFoundException extends NotFoundException`, `TicketSoldOutException extends ConflictException`.
- Identificadores, clases y paquetes en inglés. Comentarios, Javadoc y documentación en español.
## Persistencia
- `@Version private Long version;` en toda entidad mutable (más su columna `version BIGINT NOT NULL DEFAULT 0`).
- `Instant` para instantes (columnas `TIMESTAMPTZ`), `LocalDate` para fechas sin hora. Nunca `LocalDateTime` para instantes.
- `FetchType.LAZY` siempre; `@EntityGraph` o `join fetch` cuando haga falta para evitar N+1.
- `Set` para colecciones sin orden ni duplicados.
- Sin `@Data` ni `@Setter` en entidades JPA: métodos de mutación explícitos. Patrón de guardado: cargar la entidad existente, mutar, guardar (dirty checking).
- Dinero: `BigDecimal` con escala 2 y `RoundingMode.HALF_EVEN`, siempre con moneda ISO 4217.
- Índices en claves foráneas y en columnas por las que se filtra u ordena.
- Listados siempre paginados: tamaño por defecto 20, máximo 100.
## Transacciones
- `@Transactional` en los servicios de aplicación; `readOnly = true` en las consultas.
- Nunca llamadas externas lentas (pago, email, IA, APIs de terceros, subida de ficheros) dentro de una transacción de base de datos.
## API REST
- Prefijo `/api/v1`, recursos en plural y en kebab-case.
- 201 con cabecera `Location` al crear, 204 al borrar, 200 en el resto.
- `@Valid` en todo `@RequestBody`; restricciones Bean Validation en los `*Request`; invariantes de negocio en el dominio.
- Errores siempre en formato ProblemDetail (RFC 9457), generados solo por `GlobalExceptionHandler`. Campos extra: `code` (estable, en MAYÚSCULAS_CON_GUIONES_BAJOS), `errors` (validación) y `traceId`.
- Cada controller con `@Tag`; cada endpoint con `@Operation(summary = ...)` y `@ApiResponse` de sus códigos.
## Seguridad
- Todo endpoint requiere autenticación salvo la lista blanca de `SecurityConfig`, justificada en `docs/security.md`.
- Rol con `@PreAuthorize` en el controller.
- Los recursos de una promotora o un usuario se buscan siempre filtrando por propietario (`findByIdAndPromoterId`): si no es suyo, 404.
- La identidad sale del token, nunca del cuerpo de la petición.
## Eventos de dominio
- Records inmutables en `<modulo>.api.event`, en pasado: `TicketPurchasedEvent`.
- Se publican desde la capa de aplicación.
- Se consumen con `@TransactionalEventListener(phase = AFTER_COMMIT)` + `@Async`, salvo que haga falta la misma transacción; las excepciones se documentan en `docs/domain-events.md`.
- Los handlers son idempotentes: si fallan, el evento se vuelve a entregar ([ADR-007](../adr/ADR-007-registro-de-eventos.md)).
## Jobs programados
- `@Scheduled(cron = ..., zone = "Europe/Madrid")` + `@SchedulerLock` (ShedLock). Idempotentes. Con `fixedDelay` o `fixedRate` la zona no se aplica. Lo comprueba `ScheduledJobsTest`. Todos están en [`docs/scheduled-jobs.md`](../scheduled-jobs.md).
- `lockAtMostFor` tiene que superar la duración del job en el peor caso: si vence antes, otra instancia puede empezar a la vez.
## Trabajo en segundo plano y servicios externos
- `@Async` usa el pool de `spring.task.execution` (con límite) y conserva el `traceId`. No crear ejecutores propios sin motivo.
- Las APIs de terceros se llaman a través de su `*Client`, con tiempo límite, reintento, circuit breaker y comportamiento degradado documentado en [`external-clients.md`](external-clients.md).
## Errores y logging
- Nunca `IllegalArgumentException`/`IllegalStateException` para reglas de negocio o validación de datos del usuario: excepción de dominio con código.
- SLF4J. Sin datos personales, tokens ni contenido de emails en los logs. INFO por defecto.
- Prohibidos los `catch` vacíos y los `catch (Exception e)` que no relanzan ni registran con contexto.
## Tests
- Dominio: JUnit 5 + AssertJ, sin Spring (`*Test`).
- Casos de uso: con puertos falsos en memoria (`*Test`).
- Web: `@WebMvcTest` para validación, seguridad y códigos HTTP (`*Test`).
- Persistencia y flujos completos: Testcontainers con PostgreSQL (`*IT`).
- Cobertura mínima de líneas (JaCoCo, rompe el build): 70 % en total y 80 % en cada paquete de `domain` y `application`.
- Nombres `metodo_condicion_resultado` o `@DisplayName` en español.
## Documentación
- `README.md` en cada módulo con la plantilla de `module-checklist.md`.
- Javadoc en puertos, API pública y casos de uso.
- Una página en `docs/features` por funcionalidad de negocio, y su fila en `docs/modules.md` si es un módulo nuevo. `DocumentationTest` comprueba que las rutas, los códigos de error y los enlaces existen.
- ADR en `docs/adr/` para cada decisión de arquitectura.
- Lo que se nota desde fuera, en `CHANGELOG.md`.
