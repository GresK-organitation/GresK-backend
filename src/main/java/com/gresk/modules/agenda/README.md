# Módulo agenda

Responsabilidad: lo que una promotora tiene que hacer y cuándo, y mantenerlo al día con su calendario de Google o de Outlook.

## Funcionalidades

Para la promotora:

- Apuntar tareas, citas y recordatorios, sueltos o que se repiten cada día, semana o mes.
- Cambiar o borrar toda una serie, solo un día o un día y los siguientes.
- Recibir un correo antes de la hora.
- Ver en una sola lista su agenda y sus conciertos.
- Conectar un calendario de Google y otro de Outlook, sincronizarlos y desconectarlos.

## Modelo de dominio

- **`AgendaEntry`** (agregado): una tarea, una cita o un recordatorio.
  - `EntryDetails`: lo que escribe la promotora.
  - `RecurrenceRule`: cada cuánto se repite. Calcula las fechas con la hora de Madrid: una reunión de las 10 sigue a las 10 al
    cambiar la hora oficial, y una del día 31 vuelve al 31 después de un mes corto.
  - Un día cambiado o borrado de una serie es otra entrada con `seriesId` y la fecha a la que sustituye.
- **`CalendarSyncAccount`** (agregado): un calendario conectado, con sus tokens cifrados y el punto por el que va la sincronización.
- **`CalendarEventMapping`**: qué evento de fuera es cada entrada.

```mermaid
stateDiagram-v2
    [*] --> CONNECTED
    CONNECTED --> ERROR: falla el proveedor
    ERROR --> CONNECTED: la siguiente va bien
    CONNECTED --> TOKEN_EXPIRED: retira el permiso
    ERROR --> TOKEN_EXPIRED
    CONNECTED --> DISCONNECTED
    ERROR --> DISCONNECTED
    TOKEN_EXPIRED --> DISCONNECTED
    ERROR --> CONNECTED: volver a conectar
    TOKEN_EXPIRED --> CONNECTED: volver a conectar
    DISCONNECTED --> CONNECTED: volver a conectar
```

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateAgendaEntryUseCase`, `GetAgendaEntryUseCase` | Promotora | Apunta y lee | — |
| `UpdateAgendaEntryUseCase`, `DeleteAgendaEntryUseCase` | Promotora | Cambia o borra, con el alcance que elija en una serie | — |
| `CompleteTaskUseCase` | Promotora | Da por hecha una tarea | — |
| `GetAgendaViewUseCase` | Promotora | Agenda y conciertos entre dos días | — |
| `GetCalendarAuthorizationUrlUseCase`, `CompleteCalendarConnectionUseCase` | Promotora | Conecta un calendario | — |
| `ListCalendarAccountsUseCase`, `DisconnectCalendarUseCase` | Promotora | Sus calendarios | — |
| `SyncCalendarUseCase` | Promotora, job, webhook | Trae los cambios y lleva las entradas nuevas de 90 días | — |
| `HandleCalendarWebhookUseCase` | Google, Microsoft | Comprueba el aviso y sincroniza después | — |
| `SyncAllCalendarsUseCase`, `RenewCalendarWatchesUseCase`, `SendRemindersUseCase` | Job | Ver «Jobs programados» | — |

## API REST

Todo es para el rol `PROMOTER` salvo el callback y los webhooks. Lo de otra promotora responde 404.

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/agenda/entries` | Apuntar |
| GET, PUT, DELETE | `/api/v1/agenda/entries/{id}` | Leer, cambiar y borrar. En una serie, `?scope=&occurrenceDate=` |
| PATCH | `/api/v1/agenda/entries/{id}/complete` | Completar una tarea |
| GET | `/api/v1/agenda/view?from=&to=&types=` | Agenda y conciertos |
| GET | `/api/v1/agenda/calendar-sync` | Calendarios conectados |
| GET | `/api/v1/agenda/calendar-sync/{provider}/authorize` | Empezar a conectar |
| GET | `/api/v1/agenda/calendar-sync/{provider}/callback` | Vuelta del proveedor. Público; redirige a la web |
| POST | `/api/v1/agenda/calendar-sync/{id}/sync-now` | Sincronizar ya |
| DELETE | `/api/v1/agenda/calendar-sync/{id}` | Desconectar |
| POST | `/api/v1/agenda/calendar-sync/webhook/{google, outlook}` | Avisos. Públicos, con el secreto de cada canal |

La vista no va por páginas: se dibuja entera y la acota el rango, de 400 días como mucho.

## Integración con otros módulos

- **Ofrece** `AgendaApi`: apuntar una tarea a una promotora. La usa `contract` cuando se firma un contrato.
- **Usa** `EventApi` (los conciertos de la vista) y `PromoterApi` (el correo de los recordatorios).
- `overview` y `show` leen la tabla `agenda_entries` con SQL para sus resúmenes.
- No publica ni escucha eventos.

## Persistencia

`agenda_entries` (V9_1), `calendar_sync_accounts` y `calendar_event_mappings` (V20). Las dos primeras tienen `version` (V112). La
correspondencia no la necesita: solo la toca la sincronización de su cuenta, que va de una en una (`syncing_until`). Solo puede haber
una cuenta conectada por promotora y proveedor.

## Adaptadores externos

Google Calendar v3 y Microsoft Graph v1.0, con reintento y circuit breaker: `docs/engineering/external-clients.md`. Ninguna llamada
va dentro de una transacción. Los tokens se cifran con `CALENDAR_TOKEN_ENCRYPTION_KEY`, y los errores solo dicen el proveedor y el
código HTTP. Crear un evento es repetible: Google recibe el id de la entrada como id del evento, y Graph como `transactionId`.

El correo de los recordatorios sale por SMTP.

## Jobs programados

| Job | Cada | Qué hace si se repite |
|---|---|---|
| `ReminderScheduler` | 1 min | Nada: la entrada queda marcada. Si el correo falla se reintenta hasta una hora después del comienzo |
| `CalendarSyncScheduler.syncAll` | 15 min | Sigue desde el punto guardado; también con las cuentas en `ERROR` |
| `CalendarSyncScheduler.renewWatches` | 1 h | Solo toca los canales que faltan o caducan en 6 horas |

## Tests

- Dominio y casos de uso con los puertos en memoria: `RecurrenceRuleTest`, `AgendaEntryTest`, `CalendarSyncAccountTest`,
  `AgendaServicesTest`, `CalendarServicesTest`.
- Proveedores contra WireMock: `CalendarAdaptersTest`.
- Web: `AgendaControllersTest`.
- Integración con PostgreSQL: `AgendaEntriesIT`, `CalendarSyncIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.agenda.**'
```

## Decisiones y limitaciones conocidas

- **De una serie solo se avisa por correo la primera vez**, y completar una tarea que se repite las completa todas.
- **Una tarea sin fecha no sale en la vista.** Se puede leer por su id.
- **Las series no se llevan al calendario externo**, ni lo que se cambia o se borra aquí después de haberlo llevado.
- **El calendario externo manda en el título y el horario**; la nota, el color y el recordatorio son de la agenda.
- **Los avisos empiezan a llegar como mucho una hora después de conectar.** Hasta entonces sincroniza el job de cada 15 minutos.
- **Una conexión a medias se pierde si se reinicia el servidor**: está en memoria y dura diez minutos.
- **Microsoft no permite retirar un permiso desde fuera**: al desconectar Outlook solo se olvidan los tokens.
