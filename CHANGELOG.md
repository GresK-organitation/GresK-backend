# Cambios

Lo que se nota al usar o desplegar el backend. Formato de [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). El detalle técnico, con sus commits, está en
[`refactor-plan.md`](docs/engineering/refactor-plan.md).

## Sin publicar

Las decisiones de producto que quedaban abiertas. Todas, con su estado, en el [plan](docs/engineering/refactor-plan.md#decisiones-de-producto-cerradas).

### Añadido

- **Etiqueta de Gmail:** la promotora elige una (`GET /email/gmail/labels`, `PUT /email/gmail/label`) y solo se leen las conversaciones que la llevan.
- **Editar la ficha de un artista** (`PUT /artists/{id}`).
- **Hitos de votos** de Bring Them en el panel (`GET /promoters/me/bring-them/milestones`).
- **Proveedores sugeridos** para una cotización (`GET /events/{eventId}/quote/suggestions`).
- **Las necesidades de los viajeros** se borran 30 días después de la gira.
- **Un concierto pasa a terminado** 8 horas después de empezar.
- **El IVA de la entrada** (`PUT /events/{id}/ticket-vat`), 10 % mientras no se cambie.
- **Corregir una liquidación** sin pagar (`POST /finance/settlements/{settlementId}/correct`).
- **Saldo a favor** cuando los anticipos superan lo que le toca al artista.

### Cambiado

- **Gmail no se lee hasta elegir etiqueta,** tampoco en las cuentas ya conectadas.
- **Cancelar una producción** cancela su concierto y sus entradas, que quedan marcadas para devolver. No devuelve dinero: el pago es simulado.
- **Entrada en puerta** desde 6 horas antes hasta 8 después; fuera de ahí, 409 `EVENT_DOORS_CLOSED`.
- **Venta anticipada:** se comprueba al comprar; sin acceso, 403 `EARLY_ACCESS_REQUIRED`.
- **Solo valora quien tiene la entrada escaneada** (422 `REVIEW_TICKET_NOT_SCANNED`), y la nota de un artista cuenta solo esas reseñas.
- **El ADN musical de una cuenta privada** responde 404 a quien no la sigue.
- **Lo que publicó un creador retirado** deja de verse.
- **Las líneas de una cotización** nacen sin proveedor y cuentan cero hasta que se elige.
- **El resultado y las liquidaciones se calculan sin el IVA de la entrada.** Los beneficios bajan respecto a lo que se veía. Las liquidaciones ya hechas no cambian.
- **El resultado de un concierto** suma las facturas emitidas y, con la producción cerrada, usa las cifras del cierre.
- **Una liquidación se aprueba desde que empieza el concierto** (422 `SETTLEMENT_BEFORE_EVENT`) y con la taquilla al día (409 `SETTLEMENT_OUTDATED`).
- **La comisión de venta no se da por cero:** si falta, 422 `TICKETING_COMMISSION_MISSING`.
- **Una factura de gasto o de proveedor repetida** responde 409 hasta que se confirma.
- **Dos promotoras pueden vincular el mismo perfil de Spotify.**

### Corregido

- **PDF del libro de gira:** los viajes llevan su hora y ya no salen códigos en inglés.
- **Anular una liquidación** devuelve los plazos que canceló al aprobarse.

## [0.1.0-mvp] - 2026-12-25

Primera versión con la que enseñar GresK. No añade negocio nuevo: ordena, corrige y documenta lo que había, en 23 fases.

### Añadido

- **Sesiones que se renuevan solas:** access token de 15 minutos y cookie `HttpOnly` de 30 días, que se pueden revocar.
- **Límites de peticiones** por IP y por email, y comprobación del tamaño y del tipo real de cada fichero.
- **Errores con un código estable** (`code`) en todas las respuestas, en el formato Problem Details.
- **Registro de eventos con reintentos:** si falla el efecto de comprar, escanear o firmar, se vuelve a intentar.
- **Facturas rectificativas,** numeración sin huecos y facturas emitidas que no se pueden modificar.
- **Cobertura mínima, reglas de arquitectura e integración continua** que impiden subir algo roto.
- **Swagger por áreas** (público, fan, promotora y admin) con ejemplos.
- **Documentación** de arquitectura, módulos, funcionalidades, tests y despliegue.
- **Logs en JSON** en producción, con un `traceId` por petición y sin datos personales.
- **Errores en Sentry,** apagado mientras no haya `SENTRY_DSN`.
- **Métricas** en `/actuator/prometheus`: entradas vendidas y validadas, registros, correos, fallos de la IA y duración de las operaciones clave.
- **Despliegue en Render** desde `main`, con etiqueta de versión, copia diaria de la base y scripts para copiar y restaurar.
- **Demo de Barcelona,** con una gira de ejemplo, y un script que la deja como nueva antes de cada presentación.
- **Consultar si la cuenta propia es privada** (`GET /users/me/privacy`) y **nombre y dirección de una sala** para cualquier cuenta (`GET /venues/{id}/summary`).

### Cambiado

- Lo que es de otra promotora responde 404, no 403.
- Los listados van paginados, con 100 elementos como máximo.
- La contraseña pide 10 caracteres y no puede ser de las más comunes.
- Las 123 migraciones pasan a 12. Los datos de ejemplo solo se cargan en local.
- Los 29 módulos tienen la misma estructura, sin ciclos, y solo se usan por su `api`.
- Los borradores de contrato, rider y evento solo los ve su promotora.
- `/actuator/health` ya no da 503 cuando falla un servicio de terceros: sale como `DEGRADED`.
- Spring Boot 3.5.16 y librerías con los últimos parches de seguridad. Lo que no tiene parche está explicado en [`security.md`](docs/security.md#dependencias).

### Corregido

- **Entradas:** se podían vender de más con varias compras a la vez, comprar para un concierto ya empezado y escanear las de otra promotora. El QR de las compradas en la app
  no se podía validar.
- **Pagos a artistas:** los dos últimos plazos a la vez podían dejar una liquidación sin marcar como pagada.
- **Facturas:** dos a la vez podían llevar el mismo número, y el aviso de desviación comparaba importes con y sin IVA.
- **Avisos de calendario** sin el secreto correcto: se ignoraban en silencio y ahora se rechazan.
- **Perfil:** el inicio no devolvía la ciudad ni la descripción, y al editar el perfil se borraban.
- **Peticiones mal formadas:** una subida cortada o un filtro con un valor vacío respondían 500; ahora, 400.
- **En local,** con `.env` recién copiado se creaba un administrador sin email, que luego impedía crear el de verdad.
- **Portada por defecto:** apuntaba a una imagen que no existía.

### Quitado

- `JWT_EXPIRATION_MS`: la sustituyen `JWT_ACCESS_TOKEN_TTL` y `REFRESH_TOKEN_TTL`.
- `POST /finance/invoices/{id}/cancel`: una factura ya no se anula, se rectifica (`/rectify`).

### Limitaciones conocidas

- El pago es simulado y la firma de contratos no usa un proveedor externo.
- La logística de gira no tiene pantallas.
- No se puede recuperar la contraseña, verificar el email ni borrar la cuenta.
- Los límites de peticiones se cuentan en cada instancia.

### Para actualizar

- Las bases anteriores al 2026-12-24 hay que crearlas de nuevo o trasladarlas: [`database.md`](docs/database.md#bases-creadas-antes-de-la-consolidación).
- Dominios, variables y orden de publicación: [`deployment.md`](docs/deployment.md).

[0.1.0-mvp]: https://github.com/GresK-organitation/GresK-backend/releases/tag/v0.1.0-mvp
