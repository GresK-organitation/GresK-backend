# Módulo contract

Responsabilidad: los contratos de cada promotora, desde el primer borrador hasta el PDF firmado, y la prueba de lo que ha pasado con cada uno.

## Funcionalidades

Para la promotora:

- Empezar un contrato en blanco, con las cláusulas de GresK para su tipo o copiando otro, y guardarlo mientras se escribe.
- Tener su propio catálogo de cláusulas y sus plantillas, además de las de GresK.
- Guardar sus datos de empresa, su logo y su color, que se copian en cada contrato nuevo, y reutilizar las contrapartes anteriores.
- Asignarlo a una producción o dejarlo como general.
- Descargarlo en PDF, enviarlo desde su Gmail y compartirlo con un enlace de solo lectura que caduca y se puede revocar.
- Marcarlo como enviado, firmado, archivado o cancelado, y volver a borrador uno enviado para corregirlo.
- Subir el PDF firmado, que pasa por el antivirus.
- Guardar versiones durante la negociación y consultar el registro de todo lo que ha pasado.

Para quien recibe el enlace: leer el contrato sin cuenta.

## Modelo de dominio

- **`Contract`** (agregado): de una promotora. Solo se edita en borrador; a qué producción pertenece se puede cambiar siempre.
  - `ContractTerms`: lo que dice. Las dos partes (`ContractParty`), la actuación (`PerformanceDetails`), el dinero (`FinancialTerms`, con
    `PaymentTerm` y `WithholdingTax`), las cláusulas (`ContractClause`) y dónde y cuándo se firma. En un borrador puede faltar todo.
  - `ContractLayout`: cómo se ve. `ContractLinks`: producción, evento, artista y rider.
- **`ContractVersion`**: cómo estaba el contrato en un momento. No cambia; solo deja de ser la última.
- **`AuditTrailEntry`**: una línea del registro. Se añade y ya no se toca.
- **`ClauseTemplate`** y **`ContractBlueprint`** (agregados): cláusulas y contratos ya preparados. Los de sistema no tienen promotora y no se cambian.
- `ContractTokens` sustituye los datos entre corchetes (`[Recinto]`) al enseñar el contrato. Lo que falta queda como un hueco.

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> SENT
    DRAFT --> CANCELLED
    SENT --> DRAFT: volver a borrador (guarda una versión)
    SENT --> DELIVERED
    SENT --> SIGNED
    SENT --> CANCELLED
    SENT --> VOIDED
    DELIVERED --> DRAFT
    DELIVERED --> SIGNED
    DELIVERED --> CANCELLED
    DELIVERED --> VOIDED
    SIGNED --> ARCHIVED
```

`DELIVERED` y `VOIDED` los pondrá un proveedor de firma electrónica cuando lo haya. Las reglas están y se prueban, pero hoy nadie los usa.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateContractUseCase`, `CloneContractUseCase` | Promotora | Contrato en blanco, con cláusulas de sistema o copiado | — |
| `ListContractsUseCase`, `GetContractUseCase` | Promotora | Sus contratos | — |
| `UpdateContractUseCase` | Promotora | Guarda un borrador | — |
| `AssignContractUseCase` | Promotora | Lo pasa a una producción, a los generales o a los pendientes | — |
| `SendContractUseCase`, `ArchiveContractUseCase`, `CancelContractUseCase`, `ReopenContractUseCase` | Promotora | Cambian el estado | — |
| `SignContractUseCase` | Promotora | Lo da por firmado | `ContractSignedEvent` |
| `SignedPdfUseCase` | Promotora | Sube y descarga el PDF firmado; si se esperaba la firma, lo firma | `ContractSignedEvent` |
| `GenerateContractPdfUseCase`, `SendContractByEmailUseCase` | Promotora | PDF y correo | — |
| `ShareContractUseCase` | Promotora | Crea, consulta y revoca el enlace | — |
| `GetPublicContractUseCase` | Cualquiera con el enlace | Lee el contrato y cuenta la visita | — |
| `SaveContractVersionUseCase`, `ListContractVersionsUseCase` | Promotora | Versiones | — |
| `GetContractAuditTrailUseCase` | Promotora | Registro | — |
| `ListClauseTemplatesUseCase`, `CreateClauseTemplateUseCase`, `UpdateClauseTemplateUseCase`, `DeactivateClauseTemplateUseCase` | Promotora | Cláusulas | — |
| `ListContractBlueprintsUseCase`, `GetContractBlueprintUseCase`, `SaveContractBlueprintUseCase`, `DeleteContractBlueprintUseCase` | Promotora | Plantillas | — |
| `CompanyProfileUseCase`, `BrandingUseCase`, `ListCounterpartiesUseCase` | Promotora | Datos de empresa, marca y contrapartes | — |
| `NoteSignatureInAgendaUseCase` | Evento | Apunta la firma en la agenda | — |

## API REST

Todas las rutas son para el rol `PROMOTER`, salvo la pública. Lo de otra promotora responde 404.

| Método | Ruta | Descripción |
|---|---|---|
| POST, GET | `/api/v1/contracts` | Crear en blanco; listado paginado, con filtros `status` y `type` |
| POST | `/api/v1/contracts/from-template` | Crear con las cláusulas de sistema de su tipo |
| GET, PUT | `/api/v1/contracts/{contractId}` | Ver; guardar el borrador |
| POST | `/api/v1/contracts/{contractId}/clone` | Copiar |
| PUT, DELETE | `/api/v1/contracts/{contractId}/{link, linked-event}` | Asignar; quitar la producción |
| POST | `/api/v1/contracts/{contractId}/{send, sign, archive, cancel, reopen}` | Cambiar el estado |
| POST, GET | `/api/v1/contracts/{contractId}/signed-pdf` | Subir el PDF firmado; enlace de descarga de 5 minutos |
| GET | `/api/v1/contracts/{contractId}/pdf` | PDF sin firmar |
| POST | `/api/v1/contracts/{contractId}/email` | Enviarlo desde el Gmail de la promotora |
| GET, POST, DELETE | `/api/v1/contracts/{contractId}/share-link` | Enlace público |
| GET | `/api/v1/contracts/public/{shareToken}` | **Pública.** Leer el contrato compartido |
| POST, GET | `/api/v1/contracts/{contractId}/versions` | Guardar una versión; listado paginado |
| GET | `/api/v1/contracts/{contractId}/audit-trail` | Registro, paginado, lo último primero |
| GET, PUT | `/api/v1/contracts/company-profile` | Datos de empresa |
| GET, PUT | `/api/v1/contracts/branding` | Marca |
| POST | `/api/v1/contracts/branding/logo` | Subir el logo |
| GET | `/api/v1/contracts/logos/{logoId}` | Un logo propio, también los anteriores |
| GET | `/api/v1/contracts/counterparties` | Contrapartes ya usadas, paginado |
| GET, POST | `/api/v1/clause-templates` | Cláusulas, paginado; crear una propia |
| PUT, DELETE | `/api/v1/clause-templates/{templateId}` | Cambiarla; dejar de ofrecerla |
| GET, POST | `/api/v1/contract-blueprints` | Plantillas, paginado; crear una propia |
| GET, PUT, DELETE | `/api/v1/contract-blueprints/{id}` | Verla, cambiarla, borrarla |

## Integración con otros módulos

- **Ofrece** `ContractApi`: el contrato principal de cada evento (`artist`), uno propio para liquidarlo y pagarlo (`finance`) y la descarga del
  PDF firmado (`expense`). `CompanyProfileApi`: los datos fiscales de la promotora (`finance`). `PerformanceFeeApi`: el caché de los artistas
  de unas producciones (`expense`).
  `ContractDirectoryApi`: los contratos en una línea, de una producción, sin asignar o por texto (`overview`).
- **Publica** `ContractSignedEvent` y él mismo lo escucha, después del commit y en segundo plano, para apuntar la firma en la agenda.
- **Implementa** `PromoterLogoProvider`, de `rider`: el logo de la promotora para sus PDF.
- **Usa** `ArtistApi`, `RiderApi`, `EventApi` y `ShowApi` para comprobar de quién es lo que se vincula, `AgendaApi`, `PromoterMailboxApi` para
  el correo y `AttachmentScreeningApi` para el antivirus.
- Los enlaces son los de `shared.domain.share`, los mismos que usan los riders.

## Persistencia

`contracts`, `contract_versions` (V29), `contract_audit_trail` (V28), `clause_templates` (V30 a V33 y V48), `contract_blueprints`,
`contract_logos` y `promoter_company_profiles`. Los agregados tienen `version` desde la V118; en `clause_templates` se llama `lock_version`,
porque `version` ya era la revisión del texto.

El registro es de solo inserción también en la base de datos: un trigger rechaza `UPDATE`, `DELETE` y `TRUNCATE`. Sus filas solo desaparecen si
se borra el contrato entero, que la aplicación no hace nunca.

Las tablas `signature_envelopes` (V27) y `contract_templates` no las usa ningún código.

## Adaptadores externos

- `ContractPdfRenderer` (OpenPDF). `ContractPdfTexts` tiene los textos y `ContractPdfLayout`, las tipografías, los márgenes y las tablas.
- El PDF firmado va a S3 por `FileStoragePort`. Si algo falla después de subirlo, se borra; el que se sustituye se borra al final.

## Jobs programados

Ninguno.

## Tests

- Dominio: `ContractTest` (todas las transiciones, estado por estado), `ContractTermsTest`, `TemplatesTest`, `ContractTokensTest`.
- Casos de uso con los puertos en memoria: `ContractServicesTest`, `ContractDeliveryServicesTest`, `TemplateServicesTest`.
- Web y PDF: `ContractControllersTest`, `TemplateControllersTest`, `ContractPdfRendererTest`.
- Integración con PostgreSQL: `ContractLifecycleIT`, `ContractMigrationIT` y, junto a los riders, `ContractRiderAccessIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.contract.**'
```

## Decisiones y limitaciones conocidas

- **La firma se hace por fuera.** GresK guarda el PDF firmado y quién lo dio por firmado, no una firma electrónica. No hay sobre de firma: sus
  estados son los del contrato.
- **Editar un borrador no se anota en el registro**: se guarda solo cada pocos segundos. Para dejar constancia están las versiones.
- **Los números** van seguidos por promotora y año (`GRK-2026-001`). Quien crea un contrato espera a que acabe el anterior de esa promotora.
- **El correo se envía fuera de la transacción.** Si falla, el contrato sigue en borrador. El enlace creado se queda, pero no enseña nada
  hasta que el contrato se envía.
- **La retención la calcula quien redacta**: el módulo guarda los importes y no los comprueba.
- **Las versiones anteriores a la V118** no tienen jurisdicción, ciudad ni fecha.
- `ContractLinkGuard` está en `application` y no en el dominio porque pregunta a otros módulos.
