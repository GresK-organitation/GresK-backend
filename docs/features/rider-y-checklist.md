# Rider y checklist

El rider dice qué necesita el artista para tocar. Al vincularlo a un concierto se convierte en una lista de cosas por confirmar.

```mermaid
sequenceDiagram
    actor P as Promotora
    actor V as Sala
    participant R as rider
    participant M as email
    participant J as RiderAlertScheduler
    P->>R: POST /riders/from-template
    P->>R: POST /riders/{riderId}/line-items
    P->>R: POST /riders/{riderId}/publish
    P->>R: POST /riders/{riderId}/email
    R->>M: PromoterMailboxApi (su Gmail)
    M-->>V: correo con el enlace o el PDF
    V->>R: GET /riders/{riderId}/public/{token}
    P->>R: POST /events/{eventId}/rider
    R->>R: copia lo que pide el rider
    P->>R: PATCH /events/{eventId}/checklist/{entryId}/confirm
    J->>R: cada hora, conciertos a menos de 72 h
    R-->>P: aviso si falta algo obligatorio
```

## Módulos

- [`rider`](../../src/main/java/com/gresk/modules/rider/README.md): el rider, el checklist, los avisos y el PDF.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): de quién es el artista.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): el concierto al que se vincula.
- [`email`](../../src/main/java/com/gresk/modules/email/README.md): envía el correo desde el Gmail de la promotora.
- [`contract`](../../src/main/java/com/gresk/modules/contract/README.md): pone el logo del PDF y vincula riders a contratos.
- [`quotation`](../../src/main/java/com/gresk/modules/quotation/README.md): presupuesta lo que pide.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /riders` | Promotora | Crear un rider en blanco |
| `POST /riders/from-template` | Promotora | Crear un rider desde una plantilla |
| `GET /riders` | Promotora | Mis riders |
| `GET /riders/{riderId}` | Promotora | Un rider |
| `PUT /riders/{riderId}` | Promotora | Cambiar los datos generales |
| `POST /riders/{riderId}/line-items` | Promotora | Añadir un ítem |
| `POST /riders/{riderId}/line-items/{lineItemId}/fulfillment` | Promotora | Indicar quién pone un ítem |
| `POST /riders/{riderId}/line-items/{lineItemId}/substitution` | Promotora | Proponer una alternativa |
| `POST /riders/{riderId}/line-items/{lineItemId}/substitution/decision` | Promotora | Aprobar o rechazar la alternativa |
| `POST /riders/{riderId}/publish` | Promotora | Darlo por listo |
| `POST /riders/{riderId}/clone` | Promotora | Hacer una copia |
| `POST /riders/{riderId}/archive` | Promotora | Archivar |
| `GET /riders/{riderId}/pdf` | Promotora | Descargar el rider en PDF |
| `POST /riders/{riderId}/share-link` | Promotora | Crear o renovar el enlace público |
| `POST /riders/{riderId}/email` | Promotora | Enviar el rider por correo |
| `GET /riders/{riderId}/public/{token}` | Cualquiera | Ver un rider compartido |
| `POST /events/{eventId}/rider` | Promotora | Vincular un rider al concierto |
| `GET /events/{eventId}/checklist` | Promotora | Ver el checklist |
| `PUT /events/{eventId}/checklist` | Promotora | Ponerlo al día o cambiar de rider |
| `PATCH /events/{eventId}/checklist/{entryId}/confirm` | Promotora | Confirmar un punto |
| `GET /promoter/pending-riders` | Promotora | Conciertos con cosas del rider sin confirmar |
| `GET /promoter/rider-alerts` | Promotora | Mis avisos sin leer |
| `PATCH /promoter/rider-alerts/{alertId}/read` | Promotora | Marcar un aviso como leído |

## Reglas

- **Solo un rider listo** se vincula a un concierto, y cada concierto tiene un checklist.
- **El checklist es una copia.** Si el rider cambia, enseña las diferencias; al ponerlo al día se conserva lo confirmado que no ha cambiado.
- **Alternativas:** se propone un equipo equivalente y la promotora lo aprueba o lo rechaza.
- **Aviso** a menos de 72 horas si falta algo obligatorio, uno por concierto.
- **El enlace** es de solo lectura, caduca y se puede revocar.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `RIDER_INCOMPLETE` | 422 | Faltan datos para darlo por listo o vincularlo |
| `RIDER_ALREADY_PUBLISHED` | 409 | Ya estaba listo |
| `CHECKLIST_ALREADY_EXISTS` | 409 | Ese concierto ya tiene checklist |
| `SUBSTITUTION_NOT_PROPOSED` | 409 | No hay alternativa que decidir |
| `SUBSTITUTION_ALREADY_DECIDED` | 409 | La alternativa ya se decidió |
| `CHECKLIST_NOT_FOUND` | 404 | El concierto no tiene checklist |
| `RIDER_NOT_FOUND` | 404 | No existe, es de otra promotora o el enlace no vale |

## Limitaciones conocidas

- El artista no tiene acceso: las alternativas las decide la promotora en nombre de las dos partes.
