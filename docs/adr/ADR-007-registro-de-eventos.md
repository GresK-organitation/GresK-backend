# ADR-007: Límites entre módulos con Spring Modulith y registro de eventos

| Campo        | Valor |
|--------------|-------|
| **Estado**   | Aceptado |
| **Fecha**    | 2026-12-24 |
| **Afecta a** | Todo el backend |

## Contexto

Los módulos ya solo usan la `api` de los demás, pero nada impedía un ciclo ni decía qué módulo puede usar a cuál.

Los efectos de comprar, escanear o firmar van después del commit y en segundo plano. Si fallaban, o si la aplicación se paraba entre el commit y
el listener, ese sello, esa atribución o esa tarea se perdía y solo quedaba el error en el log.

## Decisión

**Límites.** Cada módulo tiene un `package-info.java` con `@ApplicationModule`, que declara qué `api` de otros puede usar. `ModulithTest` rompe el build
con una dependencia sin declarar o con un ciclo, y mantiene al día los diagramas de [`docs/modules`](../modules/README.md).

**Eventos.** Se adopta el registro de Spring Modulith (`spring-modulith-starter-jpa`):

- Cada entrega a un `@TransactionalEventListener` se guarda en `event_publication` (V122) en la transacción que publica el evento.
- Al terminar bien se **borra** (`completion-mode: delete`). Algunos eventos llevan datos de contratos y no hace falta un histórico.
- Un job propio, `event-retry-incomplete`, vuelve a entregar cada hora los que tienen entre 10 minutos y dos días. Usa ShedLock, como los demás.
  No se usa la opción de Modulith de reenviar al arrancar: con varias instancias, cada arranque reenviaría lo que otra está procesando.

Se usa Modulith 1.3, la que corresponde a Spring Boot 3.4. Al subir de versión de Boot hay que subir las dos a la vez.

## Consecuencias

- Un efecto que falla se recupera solo. La entrega es «al menos una vez», así que quien escucha tiene que ser idempotente. `AgendaApi.addTask` no lo
  era y ahora lo es.
- Cada evento con alguien que lo escucha cuesta una inserción y un borrado.
- Los eventos se guardan en JSON: cambiar su nombre o sus campos rompe los que estén a medias durante un despliegue.
- Una dependencia nueva entre módulos exige tocar `package-info.java`: se ve en la revisión.
- Ni ArchUnit ni Modulith ven el SQL que lee tablas de otro módulo. Lo vigila `CrossModuleSqlTest` con una lista cerrada.

## Alternativas descartadas

- **Dejarlo sin reintentos:** un fan que entra a un concierto y no recibe su sello no tiene forma de pedirlo.
- **Un broker (Kafka, RabbitMQ):** otra pieza que operar para comunicar módulos que viven en el mismo proceso.
- **Una tabla de salida propia:** lo mismo que da Modulith, escrito y mantenido por nosotros.
