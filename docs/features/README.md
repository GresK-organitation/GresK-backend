# Funcionalidades

Qué hace GresK, contado de principio a fin. Cada página tiene su diagrama de secuencia, los módulos que intervienen, los endpoints, las reglas y los
errores. El detalle de cada módulo está en su `README.md` ([lista](../modules.md)).

## Cuentas y acceso

| Funcionalidad | Módulos |
|---|---|
| [Registro y aprobación de promotora](registro-y-aprobacion.md) | `account`, `promoter`, `user` |

## Fan

| Funcionalidad | Módulos |
|---|---|
| [Descubrimiento y recomendación](descubrimiento-y-recomendacion.md) | `discovery`, `user`, `artist`, `event`, `review` |
| [Valoración verificada](valoracion-verificada.md) | `review`, `ticket`, `event`, `artist`, `user`, `social`, `musicdna` |
| [ADN musical y tarjeta compartible](adn-musical.md) | `musicdna`, `review`, `journal`, `ticket`, `event`, `user` |
| [Pasaporte e insignias](pasaporte-e-insignias.md) | `passport`, `ticket`, `event` |
| [Comunidad: seguir, listas, diario y creadores](comunidad.md) | `social`, `journal`, `curation`, `tastemaker`, `review`, `musicdna` |
| [Demanda por ciudad (Bring Them)](bring-them.md) | `discovery`, `user`, `promoter`, `artist` |
| [Setlist colaborativo](setlist-colaborativo.md) | `setlist`, `event` |
| [Tendencias y crónicas](tendencias-y-cronicas.md) | `trends` |

## Venta y sala

| Funcionalidad | Módulos |
|---|---|
| [Publicación de evento](publicacion-de-evento.md) | `event`, `show`, `venue`, `artist`, `promoter` |
| [Compra de entrada y pago](compra-de-entrada.md) | `ticket`, `event`, `tastemaker` |
| [Validación de QR en puerta](validacion-qr.md) | `ticket`, `event`, `passport` |

## Producción

| Funcionalidad | Módulos |
|---|---|
| [Gestión de show y opciones de recinto](produccion-y-holds.md) | `show`, `venue`, `event`, `expense`, `overview` |
| [Catálogo y verificación de recintos](recintos.md) | `venue`, `show`, `event` |
| [Cartera de artistas y EPK](cartera-de-artistas.md) | `artist`, `promoter`, `overview` |
| [Reservas de artista](reservas-de-artista.md) | `booking`, `artist`, `logistics` |
| [Agenda y sincronización de calendarios](agenda-y-calendarios.md) | `agenda`, `event`, `promoter`, `contract` |
| [Rider y checklist](rider-y-checklist.md) | `rider`, `artist`, `event`, `email`, `contract`, `quotation` |
| [Logística de gira](logistica-de-gira.md) | `logistics`, `artist`, `booking` |
| [Panel, expediente y búsqueda](panel-y-busqueda.md) | `overview`, `promoter`, `show`, `contract`, `email`, `finance`, `rider`, `agenda`, `artist`, `ticket` |

## Dinero

| Funcionalidad | Módulos |
|---|---|
| [Presupuestos y proveedores](presupuestos-y-proveedores.md) | `quotation`, `supplier`, `rider`, `event` |
| [Plan financiero, facturas y liquidación](plan-financiero-y-liquidacion.md) | `finance`, `contract`, `ticket`, `event`, `expense` |
| [Gastos y cierre de la producción](gastos-y-cierre.md) | `expense`, `show`, `contract`, `finance`, `ticket`, `email` |

## Papeleo

| Funcionalidad | Módulos |
|---|---|
| [Contratos, plantillas y firma](contratos-y-firma.md) | `contract`, `email`, `agenda`, `show`, `event`, `rider`, `artist` |
| [Email inteligente con IA](email-inteligente.md) | `email`, `show`, `event`, `overview` |

## Cómo leer estas páginas

- **Quién** es el rol que exige el endpoint. «Con sesión» admite cualquier cuenta. La lista completa de los públicos está en [`security.md`](../security.md).
- **Los errores** llegan en `application/problem+json`, con el `code` de la tabla. Además, cualquier endpoint puede responder 400 `VALIDATION_FAILED`, 401
  `AUTHENTICATION_REQUIRED`, 403 `ACCESS_DENIED` o 409 `CONCURRENT_MODIFICATION`.
- **En los diagramas**, una flecha abierta (`--)`) es un evento que se escucha en segundo plano, después de confirmar la transacción.
- **Lo que es de otra promotora** responde 404, igual que si no existiera.

`DocumentationTest` comprueba que las rutas y los códigos de estas páginas existen y que los enlaces no están rotos.
