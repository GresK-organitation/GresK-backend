# Módulo curation

Responsabilidad: las listas con las que un fan junta reseñas y entradas de su diario, las comparte y sigue las de otros.

## Funcionalidades

- Crear listas con título y descripción, privadas o públicas.
- Añadir hasta 200 reseñas o entradas de diario, ordenarlas y quitarlas.
- Descubrir listas públicas y seguirlas.

## Modelo de dominio

- **`CuratedList`** (agregado): de quién es, título, descripción, visibilidad y elementos en orden.
- `CuratedListItem`: el tipo y el id de una reseña o una entrada del diario, y su posición. Un mismo elemento no se repite.

Una lista nunca copia ni cambia lo que contiene. Si una entrada se borra o deja de ser visible, el elemento sigue en la lista y la app
lo enseña como no disponible.

Se ve una lista propia, o una pública de alguien cuya actividad se puede ver (`SocialApi`: cuenta pública, o privada a la que se
sigue). Las demás responden 404, igual que si no existieran. La regla está en `CuratedListAccess`.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `CreateCuratedListUseCase`, `UpdateCuratedListUseCase`, `DeleteCuratedListUseCase` | Dueño | Gestiona la lista | — |
| `AddListItemUseCase`, `RemoveListItemUseCase`, `ReorderListItemsUseCase` | Dueño | Gestiona lo que contiene | — |
| `GetCuratedListUseCase`, `DiscoverCuratedListsUseCase` | Fan | Abre y descubre listas | — |
| `ListMyCuratedListsUseCase`, `ListFollowedListsUseCase` | Fan | Sus listas y las que sigue | — |
| `FollowListUseCase`, `UnfollowListUseCase`, `ListListFollowersUseCase` | Fan | Seguir y ver quién sigue | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/lists` | Con sesión | Crear |
| GET, PUT, DELETE | `/api/v1/lists/{id}` | Con sesión | Leer, cambiar y borrar |
| GET | `/api/v1/lists/mine`, `/api/v1/lists/discover` | Con sesión | Mis listas y las públicas, paginadas |
| POST | `/api/v1/lists/{id}/items` | Con sesión | Añadir un elemento |
| DELETE | `/api/v1/lists/{id}/items/{itemId}` | Con sesión | Quitarlo |
| PUT | `/api/v1/lists/{id}/items/reorder` | Con sesión | Ordenar |
| POST, DELETE | `/api/v1/lists/{id}/follow` | Con sesión | Seguir y dejar de seguir |
| GET | `/api/v1/lists/{id}/followers` | Con sesión | Ids de quien la sigue, paginados |
| GET | `/api/v1/users/me/following-lists` | Con sesión | Las que sigo, paginadas |

## Integración con otros módulos

- Usa `ReviewApi` y `JournalApi` (que lo que se añade exista y se pueda ver) y `SocialApi` (qué cuentas se pueden ver).
- No ofrece `api`, no publica eventos y no escucha ninguno.

## Persistencia

`curated_lists`, `curated_list_items` y `list_followers` (V14). La versión protege la lista entera; los elementos no llevan la suya.

`uq_curated_list_items_pos` impide dos elementos en la misma posición y se comprueba al confirmar la transacción (V106), porque al
ordenar coinciden por el camino. `uq_curated_list_items_entry` impide repetirlos.

## Adaptadores externos

Ninguno.

## Jobs programados

Ninguno.

## Tests

- Dominio: `CuratedListTest`.
- Casos de uso con los puertos en memoria: `CuratedListServicesTest`.
- Web: `CuratedListControllerTest`.
- Integración con PostgreSQL, con cambios simultáneos: `CuratedListsIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.curation.**'
```

## Decisiones y limitaciones conocidas

- **Los cambios en los elementos de una persona van de uno en uno** (`UserTurnPort`), para que añadir dos a la vez no pierda ninguno.
- **Seguir una lista que se vuelve privada no la borra de las seguidas**: deja de salir, y reaparece si vuelve a ser pública.
- **Para descubrir listas se consulta antes quién tiene alguna pública**, y a `social` cuáles de esas cuentas no se pueden ver. Con
  decenas de miles de autores habrá que guardar ese dato junto a la lista.
- **Los seguidores de una lista se devuelven solo con su id**: la app los usa para el contador y para saber si ya la sigue.
