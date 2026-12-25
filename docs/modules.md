# Módulos

El backend son 29 módulos en `com.gresk.modules` y una base común, `com.gresk.shared`, que no usa ninguno. Cada uno es un dominio de negocio con su
[arquitectura hexagonal](architecture.md) y su `README.md`: funcionalidades, modelo, endpoints, integraciones y limitaciones.

- **API pública:** lo único que los demás módulos pueden usar. «—» es que nadie necesita nada de él.
- **Eventos:** se escuchan en segundo plano, después de confirmar la transacción, salvo los dos del registro ([`domain-events.md`](domain-events.md)).
- **Reglas y consultas que leen tablas de otro módulo:** [`modules/README.md`](modules/README.md).

## Cuentas

| Módulo | Responsabilidad | API pública | Publica | Escucha |
|---|---|---|---|---|
| [`account`](../src/main/java/com/gresk/modules/account/README.md) | Quién puede entrar y con qué rol: cuentas, contraseñas y sesiones | `AccountApi` | `UserRegisteredEvent`, `PromoterRegisteredEvent` | — |

## Catálogo

| Módulo | Responsabilidad | API pública | Publica | Escucha |
|---|---|---|---|---|
| [`venue`](../src/main/java/com/gresk/modules/venue/README.md) | Salas de conciertos y su ficha técnica, comunes a todas las promotoras | `VenueApi` | — | — |
| [`event`](../src/main/java/com/gresk/modules/event/README.md) | Ficha de cada concierto y reglas para venderlo | `EventApi`, `EventCatalogApi`, `EventListingApi`, `EventRatingApi`, `EventTicketingApi` | `EventCancelledEvent` | — |

## Venta

| Módulo | Responsabilidad | API pública | Publica | Escucha |
|---|---|---|---|---|
| [`ticket`](../src/main/java/com/gresk/modules/ticket/README.md) | Vender entradas y validarlas en la puerta | `EarlyAccessProvider`, `TicketApi` | `TicketPurchasedEvent`, `TicketUsedEvent` | `EventCancelledEvent` |

## Fan

| Módulo | Responsabilidad | API pública | Publica | Escucha |
|---|---|---|---|---|
| [`user`](../src/main/java/com/gresk/modules/user/README.md) | Perfil del fan, sus puntos y lo que se le recomienda | `UserApi` | — | `UserRegisteredEvent` |
| [`review`](../src/main/java/com/gresk/modules/review/README.md) | Valoraciones de los conciertos y su verificación | `ReviewApi` | `ReviewSubmittedEvent` | — |
| [`setlist`](../src/main/java/com/gresk/modules/setlist/README.md) | Qué canciones sonaron, reconstruido por el público | — | `SetlistConfirmedEvent` | — |
| [`discovery`](../src/main/java/com/gresk/modules/discovery/README.md) | Explora, el radar, el GresK Score y los votos de Bring Them | — | `DemandSignalRaisedEvent`, `DemandSignalWithdrawnEvent`, `CityDemandThresholdReachedEvent` | — |
| [`musicdna`](../src/main/java/com/gresk/modules/musicdna/README.md) | Las seis notas que resumen cómo vive cada persona la música en directo | — | — | `ReviewSubmittedEvent`, `JournalEntryCreatedEvent` |
| [`passport`](../src/main/java/com/gresk/modules/passport/README.md) | Sellos, niveles, insignias y acceso anticipado | — | `StampEarnedEvent` | `TicketUsedEvent` |
| [`social`](../src/main/java/com/gresk/modules/social/README.md) | Quién sigue a quién y quién ve la actividad de cada cuenta | `SocialApi` | `UserFollowedEvent`, `FollowRequestedEvent` | — |
| [`journal`](../src/main/java/com/gresk/modules/journal/README.md) | Diario de conciertos, con fotos y vídeos | `JournalApi` | `JournalEntryCreatedEvent` | — |
| [`curation`](../src/main/java/com/gresk/modules/curation/README.md) | Listas de reseñas y entradas del diario | — | — | — |
| [`tastemaker`](../src/main/java/com/gresk/modules/tastemaker/README.md) | Creadores, sus recomendaciones y las ventas que traen | — | — | `TicketPurchasedEvent` |
| [`trends`](../src/main/java/com/gresk/modules/trends/README.md) | Clasificaciones públicas y crónicas de los medios | — | — | — |

## CRM de la promotora

| Módulo | Responsabilidad | API pública | Publica | Escucha |
|---|---|---|---|---|
| [`promoter`](../src/main/java/com/gresk/modules/promoter/README.md) | Perfil de la promotora y las cifras de su panel | `PromoterApi` | — | `PromoterRegisteredEvent` |
| [`artist`](../src/main/java/com/gresk/modules/artist/README.md) | Cartera de artistas: ficha, EPK, equipo, documentos y métricas | `ArtistApi`, `ArtistCatalogApi`, `ArtistTeamApi` | — | — |
| [`show`](../src/main/java/com/gresk/modules/show/README.md) | Expediente de cada producción, de la idea a la liquidación | `ShowApi`, `ShowDirectoryApi`, `ShowFinancesApi` | — | — |
| [`booking`](../src/main/java/com/gresk/modules/booking/README.md) | Fechas reservadas para los artistas | `BookingApi` | — | — |
| [`agenda`](../src/main/java/com/gresk/modules/agenda/README.md) | Tareas, citas y calendarios de Google y Outlook | `AgendaApi` | — | — |
| [`rider`](../src/main/java/com/gresk/modules/rider/README.md) | Lo que cada artista necesita para tocar y qué falta por confirmar | `PromoterLogoProvider`, `RiderApi` | — | — |
| [`logistics`](../src/main/java/com/gresk/modules/logistics/README.md) | Giras: equipo, trayectos, hoteles y libro de gira. Solo por la API | — | — | — |
| [`supplier`](../src/main/java/com/gresk/modules/supplier/README.md) | Directorio de proveedores y sus precios | `SupplierApi` | — | — |
| [`quotation`](../src/main/java/com/gresk/modules/quotation/README.md) | Cuánto cuesta montar un concierto según su rider | — | — | — |
| [`finance`](../src/main/java/com/gresk/modules/finance/README.md) | Presupuesto, facturas, liquidaciones y plazos | `ArtistPaymentApi`, `ContractPaymentsApi`, `InstallmentApi`, `ProductionCostProvider` | — | — |
| [`expense`](../src/main/java/com/gresk/modules/expense/README.md) | Gastos reales de una producción y su cierre | — | — | — |
| [`contract`](../src/main/java/com/gresk/modules/contract/README.md) | Contratos, plantillas, versiones y PDF firmado | `CompanyProfileApi`, `ContractApi`, `ContractDirectoryApi`, `PerformanceFeeApi` | `ContractSignedEvent` | `ContractSignedEvent` |
| [`email`](../src/main/java/com/gresk/modules/email/README.md) | Gmail de la promotora, clasificado, con borradores que ella aprueba | `AttachmentScreeningApi`, `EmailAttachmentApi`, `EmailDirectoryApi`, `PromoterMailboxApi` | `EmailReceivedEvent`, `ThreadActivityEvent` | `EmailReceivedEvent`, `ThreadActivityEvent` |
| [`overview`](../src/main/java/com/gresk/modules/overview/README.md) | Junta lo de otros módulos: expediente, pendientes y buscador | — | — | — |

## Grafo de dependencias

Cada módulo solo usa módulos de capas anteriores, así que no hay ciclos:

| Capa | Módulos |
|---|---|
| 0 | `account`, `supplier`, `trends`, `venue` |
| 1 | `promoter` |
| 2 | `artist` |
| 3 | `booking`, `event` |
| 4 | `agenda`, `logistics`, `setlist`, `show`, `ticket`, `user` |
| 5 | `email`, `passport`, `social`, `tastemaker` |
| 6 | `journal`, `review`, `rider` |
| 7 | `contract`, `curation`, `discovery`, `musicdna`, `quotation` |
| 8 | `finance` |
| 9 | `expense`, `overview` |

El grafo completo, con cada flecha y qué usa cada módulo, está en **[`modules/graph.md`](modules/graph.md)**. Lo genera `ModulithTest` a partir del código y el build falla
si no está al día. Esta es la vista por áreas; una flecha discontinua es solo un evento:

```mermaid
flowchart BT
    a0["<b>Cuentas</b><br/>account"]
    a1["<b>Perfiles</b><br/>user, promoter"]
    a2["<b>Catálogo</b><br/>venue, artist, event"]
    a3["<b>Venta</b><br/>ticket"]
    a4["<b>Fan</b><br/>review, setlist, discovery, musicdna, passport, social, journal, curation, tastemaker"]
    a5["<b>Producción</b><br/>show, booking, agenda, rider, logistics"]
    a6["<b>Dinero</b><br/>supplier, quotation, finance, expense"]
    a7["<b>Papeleo</b><br/>contract, email"]
    a8["<b>Resumen</b><br/>overview"]
    a9["<b>Tendencias</b><br/>trends"]
    a2 --> a1
    a6 --> a2
    a6 --> a7
    a6 --> a5
    a6 --> a3
    a4 --> a2
    a4 --> a0
    a4 --> a1
    a4 --> a3
    a7 --> a2
    a7 --> a5
    a1 --> a2
    a1 -.-> a0
    a5 --> a2
    a5 --> a7
    a5 --> a1
    a8 --> a2
    a8 --> a6
    a8 --> a7
    a8 --> a5
    a8 --> a3
    a3 --> a2
```

Entre áreas sí hay flechas en los dos sentidos; entre módulos, nunca. `trends` no usa ninguna `api`: lee con SQL las tablas que necesita.
