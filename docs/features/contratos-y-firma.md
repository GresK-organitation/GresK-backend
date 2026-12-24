# Contratos, plantillas y firma

Del borrador al PDF firmado. **La firma se hace por fuera**: GresK guarda el PDF firmado y quién lo dio por firmado, no una firma electrónica.

```mermaid
sequenceDiagram
    actor P as Promotora
    actor A as Artista o agencia
    participant C as contract
    participant M as email
    participant S3 as S3
    participant AG as agenda
    P->>C: POST /contracts/from-template
    P->>C: PUT /contracts/{contractId} (se guarda solo)
    P->>C: POST /contracts/{contractId}/email
    C->>M: PromoterMailboxApi, fuera de la transacción
    M-->>A: correo con el PDF o el enlace
    C->>C: DRAFT pasa a SENT
    A->>C: GET /contracts/public/{shareToken}
    A-->>P: devuelve el PDF firmado
    P->>C: POST /contracts/{contractId}/signed-pdf
    C->>M: AttachmentScreeningApi (antivirus)
    C->>S3: guardar el PDF
    C->>C: SENT pasa a SIGNED
    C--)C: ContractSignedEvent
    C->>AG: AgendaApi (tarea, si es de actuación y tiene evento)
```

## Módulos

- [`contract`](../../src/main/java/com/gresk/modules/contract/README.md): contratos, versiones, plantillas, enlaces y PDF firmado.
- [`email`](../../src/main/java/com/gresk/modules/email/README.md): envía desde el Gmail de la promotora y pasa el antivirus.
- [`agenda`](../../src/main/java/com/gresk/modules/agenda/README.md): apunta la firma.
- [`show`](../../src/main/java/com/gresk/modules/show/README.md): la producción a la que pertenece.
- [`event`](../../src/main/java/com/gresk/modules/event/README.md): el concierto vinculado.
- [`rider`](../../src/main/java/com/gresk/modules/rider/README.md): el rider que se adjunta.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): el artista contratado.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /contracts` | Promotora | Crear un contrato en blanco |
| `POST /contracts/from-template` | Promotora | Crear un contrato con las cláusulas de su tipo |
| `GET /contracts` | Promotora | Mis contratos |
| `GET /contracts/{contractId}` | Promotora | Un contrato |
| `PUT /contracts/{contractId}` | Promotora | Guardar un borrador |
| `POST /contracts/{contractId}/clone` | Promotora | Hacer una copia |
| `PUT /contracts/{contractId}/link` | Promotora | Asignarlo a una producción o a los generales |
| `GET /contracts/{contractId}/pdf` | Promotora | Descargar el contrato en PDF |
| `POST /contracts/{contractId}/email` | Promotora | Enviar el contrato por correo |
| `POST /contracts/{contractId}/share-link` | Promotora | Crear o renovar el enlace público |
| `DELETE /contracts/{contractId}/share-link` | Promotora | Revocar el enlace público |
| `GET /contracts/public/{shareToken}` | Cualquiera | Ver un contrato compartido |
| `POST /contracts/{contractId}/send` | Promotora | Marcarlo como enviado |
| `POST /contracts/{contractId}/reopen` | Promotora | Volver a borrador |
| `POST /contracts/{contractId}/sign` | Promotora | Marcarlo como firmado |
| `POST /contracts/{contractId}/signed-pdf` | Promotora | Subir el PDF firmado |
| `GET /contracts/{contractId}/signed-pdf` | Promotora | Descargar el PDF firmado |
| `POST /contracts/{contractId}/archive` | Promotora | Archivar un contrato firmado |
| `POST /contracts/{contractId}/cancel` | Promotora | Cancelar un contrato sin firmar |
| `GET /contracts/{contractId}/versions` | Promotora | Versiones guardadas |
| `POST /contracts/{contractId}/versions` | Promotora | Guardar una versión |
| `GET /contracts/{contractId}/audit-trail` | Promotora | Registro del contrato |
| `GET /clause-templates` | Promotora | Cláusulas que puedo usar |
| `POST /clause-templates` | Promotora | Crear una cláusula propia |
| `GET /contract-blueprints` | Promotora | Plantillas que puedo usar |
| `POST /contract-blueprints` | Promotora | Crear una plantilla propia |
| `GET /contracts/company-profile` | Promotora | Mis datos de empresa |
| `PUT /contracts/company-profile` | Promotora | Guardar mis datos de empresa |
| `GET /contracts/branding` | Promotora | Mi marca |
| `PUT /contracts/branding` | Promotora | Guardar mi marca |

## Reglas

- **Estados:** `DRAFT` → `SENT` → `SIGNED` → `ARCHIVED`, o `CANCELLED` antes de firmar. `DELIVERED` y `VOIDED` existen en el modelo, reservados para un proveedor de firma electrónica: hoy nadie los usa.
- **Solo se edita en borrador.** Volver a borrador uno enviado guarda una versión de cómo estaba.
- **Números** seguidos por promotora y año: `GRK-AAAA-NNN`.
- **Cláusulas y plantillas** propias, además de las de GresK, que no se pueden cambiar.
- **PDF firmado:** 15 MB como mucho, con antivirus. Subirlo da el contrato por firmado.
- **El registro** apunta todo lo que pasa y no se puede cambiar.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `INVALID_CONTRACT_STATUS_TRANSITION` | 422 | El estado no permite la operación |
| `INVALID_CONTRACT_DATA` | 400 | Un dato del contrato no es válido |
| `INVALID_SIGNED_PDF` | 422 | El fichero no es un PDF válido o pesa demasiado |
| `CONTRACT_SHOW_NOT_OWNED` | 422 | La producción es de otra promotora |
| `SYSTEM_TEMPLATE_READ_ONLY` | 403 | Se intenta cambiar una plantilla de GresK |
| `GMAIL_NOT_CONNECTED` | 409 | No hay Gmail conectado para enviarlo |
| `EMAIL_SEND_FAILED` | 502 | Gmail no ha aceptado el correo |
| `CONTRACT_NOT_FOUND` | 404 | No existe, es de otra promotora o el enlace no vale |

## Limitaciones conocidas

- No hay firma electrónica.
- La retención la escribe quien redacta: no se comprueba.
