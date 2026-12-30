# Jobs programados

Todo lo que el backend hace solo, sin que nadie lo pida. `ScheduledJobsTest` comprueba que esta lista está completa, que cada job tiene su
bloqueo y que los que van a una hora fija usan la de Madrid.

- **Bloqueo:** todos llevan `@SchedulerLock` (ShedLock, tabla `shedlock`). Con varias instancias del backend, cada vuelta la hace una sola. «Máximo»
  es cuánto dura el bloqueo si la instancia se cae a medias.
- **Zona:** los que tienen hora fija (cron) usan `Europe/Madrid`. En los que van por intervalos la zona no se aplica: cuentan desde que acaba la vuelta
  anterior, o desde que empieza en `event-apply-flash-deals`.
- **Apagarlos:** `gresk.scheduling.enabled=false`. Lo usa el perfil `test`.
- **Añadir uno:** en `<modulo>/infrastructure/scheduling`, solo con la llamada a su caso de uso, y una fila aquí.

| Job (nombre del bloqueo) | Módulo | Qué hace | Cuándo | Zona | Máximo | Por qué se puede repetir |
|---|---|---|---|---|---|---|
| `purge-expired-sessions` | `account` | Borra las sesiones caducadas | Cada día a las 4:15 | Madrid | 15 min | Lo borrado ya no está |
| `agenda-reminder-emails` | `agenda` | Envía los recordatorios que tocan | Cada minuto | — | 15 min | Cada entrada queda marcada al avisar |
| `calendar-poll-accounts` | `agenda` | Sincroniza los calendarios de Google y Outlook | Cada 15 min | — | 1 h | Cada cuenta sigue desde donde se quedó |
| `calendar-renew-watches` | `agenda` | Renueva los avisos de cambios de esos calendarios | Cada hora | — | 1 h | Solo toca los que faltan o van a caducar |
| `artist-collect-metrics` | `artist` | Mide a los artistas en Spotify | Cada 3 días a las 3:00 (días 1, 4, 7…) | Madrid | 6 h | Una medición por artista y día |
| `artist-collect-traction` | `artist` | Mide a los artistas en Bandsintown | Cada 3 días a las 5:00 (días 1, 4, 7…) | Madrid | 6 h | Una medición por artista y día |
| `artist-purge-snapshots` | `artist` | Borra las mediciones viejas | El día 1 a las 4:00 | Madrid | 1 h | Lo borrado ya no está |
| `artist-document-expiry` | `artist` | Avisa de los documentos que van a caducar | Cada día a las 6:00 | Madrid | 1 h | Cada aviso enviado queda apuntado |
| `booking-expire-holds` | `booking` | Caduca las opciones de fecha vencidas | Cada minuto | — | 5 min | Solo toca las que siguen en opción |
| `discovery-recalculate-profiles` | `discovery` | Recalcula los perfiles de descubrimiento | Los martes a las 3:00 | Madrid | 4 h | Da el mismo resultado |
| `discovery-refresh-event-flags` | `discovery` | Pone al día el próximo concierto de cada artista | Cada día a las 6:00 | Madrid | 1 h | Da el mismo resultado |
| `discovery-musicbrainz-enrich` | `discovery` | Completa los artistas con MusicBrainz, a una petición por segundo | El día 1 a las 4:00 | Madrid | 12 h | Solo busca los que aún no tienen sus datos |
| `email-recover-pending` | `email` | Vuelve a intentar los correos sin clasificar | Cada 30 s | — | 10 min | Cada correo se reserva antes de clasificarlo |
| `email-poll-mailboxes` | `email` | Trae los correos nuevos de los buzones | Cada 15 min | — | 1 h | Un mensaje repetido no se guarda dos veces |
| `email-renew-watches` | `email` | Renueva los avisos de Gmail | Cada 6 horas | — | 1 h | Solo toca los que faltan o caducan en dos días |
| `event-apply-flash-deals` | `event` | Activa y termina las rebajas de última hora | Cada minuto | — | 5 min | Solo toca las que tienen algo pendiente |
| `event-finish-past` | `event` | Da por terminados los conciertos que empezaron hace más de 8 horas | Cada 10 min | — | 30 min | Solo toca los que siguen a la venta |
| `music-dna-recalculate` | `musicdna` | Recalcula el ADN musical de quien está activo | Los domingos a las 4:00 | Madrid | 4 h | Solo añade otra foto igual al histórico |
| `purge-travel-needs` | `logistics` | Borra las necesidades de los viajeros de giras acabadas hace 30 días | Cada día a las 4:30 | Madrid | 15 min | Lo borrado ya no está |
| `rider-alerts` | `rider` | Avisa de lo que falta por confirmar para un concierto | Cada hora | — | 50 min | Cada checklist queda marcado al avisar |
| `show-expire-holds` | `show` | Caduca las opciones vencidas de las producciones | Cada minuto | — | 5 min | Solo toca las que siguen en opción |
| `expire-pending-tickets` | `ticket` | Libera las plazas de las compras sin pagar | Cada minuto | Madrid | 5 min | Solo toca las que siguen pendientes de pago |
| `trends-ingest-chronicles` | `trends` | Trae las crónicas nuevas de los medios aprobados | Cada 30 min (`gresk.trends.feeds.polling-interval-ms`) | — | 1 h | Compara con lo guardado antes de guardar |
| `event-retry-incomplete` | `shared` | Vuelve a entregar los eventos que nadie terminó de procesar ([`domain-events.md`](domain-events.md#si-falla-quien-escucha)) | Cada hora, y un minuto después de arrancar | — | 50 min | Quienes escuchan son idempotentes |

Cada ejecución lleva su propio `traceId` en los logs ([`observability.md`](observability.md#seguir-una-petición)).
