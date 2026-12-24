# Agenda y sincronización de calendarios

Tareas, citas y recordatorios junto a los conciertos, y sincronizados con Google Calendar o con Outlook.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant A as agenda
    participant C as Google o Microsoft
    participant DB as PostgreSQL
    P->>A: GET /agenda/calendar-sync/{provider}/authorize
    A-->>P: dirección de permiso, con un state de un solo uso
    P->>C: da permiso
    C->>A: GET /agenda/calendar-sync/{provider}/callback
    A->>C: canjea el código, fuera de la transacción
    A->>DB: cuenta conectada, tokens cifrados
    loop cada 15 minutos, por aviso o a mano
        A->>C: cambios desde la última vez
        A->>DB: entradas nuevas, cambiadas y borradas
        A->>C: entradas nuevas de los próximos 90 días
    end
    C->>A: aviso de cambios (webhook)
    P->>A: POST /agenda/entries
    A-->>P: correo antes de la hora, si se pidió
```

## Módulos

- [`agenda`](../../src/main/java/com/gresk/modules/agenda/README.md): las entradas, los recordatorios y los calendarios conectados.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): los conciertos de la vista.
- [`promoter`](../../src/main/java/com/gresk/modules/promoter/README.md): el correo de los recordatorios.
- [`contract`](../../src/main/java/com/gresk/modules/contract/README.md): apunta una tarea cuando se firma un contrato.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /agenda/view` | Promotora | La agenda entre dos días |
| `POST /agenda/entries` | Promotora | Añadir una tarea, una cita o un recordatorio |
| `GET /agenda/entries/{id}` | Promotora | Una entrada |
| `PUT /agenda/entries/{id}` | Promotora | Cambiar una entrada |
| `DELETE /agenda/entries/{id}` | Promotora | Borrar una entrada |
| `PATCH /agenda/entries/{id}/complete` | Promotora | Completar una tarea |
| `GET /agenda/calendar-sync` | Promotora | Mis calendarios |
| `GET /agenda/calendar-sync/{provider}/authorize` | Promotora | Empezar a conectar un calendario |
| `GET /agenda/calendar-sync/{provider}/callback` | Cualquiera | Vuelta del proveedor |
| `POST /agenda/calendar-sync/{id}/sync-now` | Promotora | Sincronizar ya |
| `DELETE /agenda/calendar-sync/{id}` | Promotora | Desconectar |
| `POST /agenda/calendar-sync/webhook/google` | Cualquiera | Recibir un aviso de cambios de Google Calendar |
| `POST /agenda/calendar-sync/webhook/outlook` | Cualquiera | Recibir un aviso de cambios de Outlook |

## Reglas

- **Series:** cada día, semana o mes. Se puede cambiar o borrar toda la serie, un día o ese día y los siguientes. Las horas son de Madrid.
- **El calendario externo manda** en el título y el horario; la nota, el color y el recordatorio son de la agenda.
- **Se llevan fuera** las entradas nuevas de los próximos 90 días, 500 por vuelta como mucho. Las series no.
- **Recordatorios:** un job cada minuto. Si el correo falla, se reintenta hasta una hora después del comienzo.
- **Los webhooks** son públicos, pero cada aviso trae un secreto que se comprueba.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `INVALID_AGENDA_ENTRY` | 422 | Los datos no encajan con el tipo de entrada |
| `OCCURRENCE_DATE_REQUIRED` | 400 | Falta decir qué día de la serie se cambia |
| `INVALID_OAUTH_STATE` | 400 | El permiso ha tardado más de 10 minutos o no es suyo |
| `CALENDAR_ACCOUNT_ALREADY_CONNECTED` | 409 | Ya hay un calendario de ese proveedor |
| `CALENDAR_SYNC_IN_PROGRESS` | 409 | Ya se está sincronizando |
| `CALENDAR_AUTHORIZATION_LOST` | 422 | Se ha retirado el permiso: hay que volver a conectar |
| `CALENDAR_PROVIDER_FAILED` | 502 | Google o Microsoft no responde |
| `AGENDA_ENTRY_NOT_FOUND` | 404 | No existe o es de otra promotora |

## Limitaciones conocidas

- Lo que se cambia o se borra en la agenda después de llevarlo fuera no se actualiza allí.
- De una serie solo se avisa por correo la primera vez.
