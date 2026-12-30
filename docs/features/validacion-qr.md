# Validación de QR en puerta

La promotora escanea el QR con el móvil. Una entrada solo vale una vez y cerca de la hora del concierto, y al usarla el fan recibe su sello del pasaporte.

```mermaid
sequenceDiagram
    actor S as Puerta (promotora)
    participant T as ticket
    participant DB as PostgreSQL
    participant P as passport
    S->>T: POST /tickets/{id}/scan
    T->>DB: lee la entrada y la bloquea
    T->>T: ¿el concierto es de esta promotora?
    T->>T: Ticket.markAsUsed
    T->>T: ¿es la hora? (event)
    alt válida
        T->>DB: entrada en USED
        T-->>S: 200
        T--)P: TicketUsedEvent
        P->>DB: sello, nivel e insignias
    else ya usada
        T-->>S: 409 TICKET_ALREADY_USED
    end
    S->>T: GET /events/{eventId}/access-stats
    T-->>S: vendidas, dentro y ritmo cada 15 minutos
```

## Módulos

- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): valida la entrada y cuenta la gente dentro.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): de quién es el concierto y si ya se puede entrar.
- [`passport`](../../src/main/java/com/gresk/modules/passport/README.md): pone el sello.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /tickets/{id}/scan` | Promotora | Validar una entrada en la puerta |
| `GET /events/{eventId}/access-stats` | Promotora | Entrada de público en mi evento, en directo |

## Reglas

- **El QR lleva el id de la entrada**, que es un UUID aleatorio.
- **Dos puertas a la vez:** la fila se bloquea al leerla, así que solo una de las dos la da por buena.
- **Una entrada de otra promotora** responde 404, igual que si no existiera.
- **La hora:** se valida desde 6 horas antes del concierto hasta 8 después de que empiece.
- **El sello va aparte:** si el pasaporte falla, la entrada sigue siendo válida y el sello se reintenta.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `TICKET_ALREADY_USED` | 409 | Ya se ha escaneado antes |
| `TICKET_…` | 409 | Está cancelada o sin pagar. El código lleva el estado: `TICKET_CANCELLED`, `TICKET_PENDING_PAYMENT` |
| `EVENT_DOORS_CLOSED` | 409 | Es demasiado pronto o demasiado tarde, o el concierto está cancelado |
| `TICKET_NOT_FOUND` | 404 | No existe o es de un concierto de otra promotora |

## Limitaciones conocidas

- Hace falta conexión: no hay modo sin red.
