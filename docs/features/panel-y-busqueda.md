# Panel, expediente y búsqueda

Lo que está repartido por módulos, junto: las cifras del panel, el expediente de cada producción, lo que falta por asignar y un buscador.

```mermaid
sequenceDiagram
    actor P as Promotora
    participant O as overview
    participant S as show
    participant M as contract, email, finance, rider, agenda y ticket
    participant PR as promoter
    P->>PR: GET /promoters/me/dashboard
    PR-->>P: ingresos, conciertos, asistentes y aforo
    P->>O: GET /shows/{showId}/overview
    O->>S: ShowApi (¿es suya?)
    O->>M: las api de cada módulo
    O-->>P: papeles, pagos, tareas y qué falta
    P->>O: GET /unassigned
    O-->>P: correos y contratos sin producción
    P->>O: GET /search
    O-->>P: producciones, artistas, contratos y correos
```

## Módulos

- [`overview`](../../src/main/java/com/gresk/modules/overview/README.md): junta los datos y no guarda nada.
- [`promoter`](../../src/main/java/com/gresk/modules/promoter/README.md): el perfil y las cifras del panel.
- [`show`](../../src/main/java/com/gresk/modules/show/README.md): las producciones.
- [`contract`](../../src/main/java/com/gresk/modules/contract/README.md): los contratos.
- [`email`](../../src/main/java/com/gresk/modules/email/README.md): los correos.
- [`finance`](../../src/main/java/com/gresk/modules/finance/README.md): los plazos.
- [`rider`](../../src/main/java/com/gresk/modules/rider/README.md): cuánto falta por confirmar.
- [`agenda`](../../src/main/java/com/gresk/modules/agenda/README.md): las tareas.
- [`artist`](../../src/main/java/com/gresk/modules/artist/README.md): los artistas.
- [`ticket`](../../src/main/java/com/gresk/modules/ticket/README.md): lo vendido.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `GET /promoters/me` | Promotora | Mi perfil |
| `PUT /promoters/me` | Promotora | Editar mi perfil |
| `PATCH /promoters/me/logo` | Promotora | Cambiar mi logo |
| `GET /promoters/me/dashboard` | Promotora | Mi panel |
| `GET /promoters/me/events` | Promotora | Mis conciertos con sus ventas |
| `GET /promoters/me/artists/recent` | Promotora | Artistas que he programado |
| `GET /shows/{showId}/overview` | Promotora | Expediente de una producción |
| `GET /unassigned` | Promotora | Sin asignar |
| `GET /search` | Promotora | Buscar en todo |
| `GET /artists/{artistId}/tour-history` | Promotora | Ver cómo fueron los conciertos de un artista conmigo |

## Reglas

- **`overview` solo lee** y solo por las `api` de los demás módulos. No tiene tablas.
- **Todo se filtra por promotora:** lo que es de otra no sale, y pedirlo por su id responde 404.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `SHOW_NOT_FOUND` | 404 | La producción no existe o es de otra promotora |
| `PROMOTER_NOT_FOUND` | 404 | La cuenta no tiene perfil de promotora |

## Limitaciones conocidas

- El historial de un artista sale vacío: solo cuenta eventos en `FINISHED`, y todavía nada los lleva a ese estado.
