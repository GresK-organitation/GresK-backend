# Cómo contribuir

El código es propietario ([`LICENSE`](LICENSE)): esta guía es para el equipo y para quien tenga permiso.

Antes de empezar: [`docs/architecture.md`](docs/architecture.md) para situarte y [`docs/engineering/conventions.md`](docs/engineering/conventions.md), que es la norma.

## Ramas

- **`dev`** es la rama de trabajo y la de por defecto. Los pull request van contra ella.
- **`main`** es la rama estable. Está sin actualizar desde marzo de 2026: hasta la primera publicación, lo bueno está en `dev`.
- Una rama por cambio, con el tipo delante: `feat/reembolsos`, `fix/doble-escaneo`, `docs/guia-despliegue`.

## Commits

[Conventional Commits](https://www.conventionalcommits.org/es/) en español, con el módulo como ámbito:

```
feat(ticket): devolver el importe si falla la confirmación
fix(event): no vender entradas de un concierto empezado
refactor(rider): separar el PDF en textos y maquetación
```

- **Tipos:** `feat`, `fix`, `refactor`, `perf`, `test`, `docs`, `chore`.
- **Pequeños y atómicos.** No mezcles un refactor con un cambio de comportamiento.
- **Nunca secretos** ni datos personales. La CI busca secretos en todo el historial.

## Crear un módulo

Un ejemplo pequeño para copiar es [`setlist`](src/main/java/com/gresk/modules/setlist); el más completo, [`ticket`](src/main/java/com/gresk/modules/ticket).

1. **¿Hace falta?** Un módulo es un dominio de negocio con sus tablas. Si solo es una pantalla nueva, va en el que ya tiene los datos.
2. **Crea la carpeta** `src/main/java/com/gresk/modules/<modulo>`. Solo las subcarpetas que uses:

   ```
   <modulo>/
     package-info.java        qué módulos puede usar
     README.md                con la plantilla
     api/                     lo que ofrece a otros: *Api, *View y event/*Event
     domain/
       model/                 agregados y value objects
       exception/             errores con su código
       port/out/              *Repository, *Gateway, *Port
     application/
       port/in/               *UseCase
       usecase/               *Service
       command/, query/, dto/
     infrastructure/
       web/                   *Controller, dto/ y mapper/
       persistence/           entity/, repository/, mapper/ y adapter/
       adapter/<servicio>/    clientes externos
       event/, scheduling/, config/
   ```

3. **Declara sus dependencias** en `package-info.java`. Usar otro módulo sin declararlo rompe el build:

   ```java
   /** Una frase con su responsabilidad. */
   @ApplicationModule(id = "reembolso", allowedDependencies = {"shared", "ticket :: api"})
   package com.gresk.modules.reembolso;
   ```

   Si ofrece algo, `api/package-info.java` lleva `@NamedInterface("api")`; con eventos, `api/event/package-info.java` lleva el suyo. Cópialos de `ticket`.
4. **Empieza por el dominio** y sus tests. Después el caso de uso, la persistencia con su [migración](#crear-una-migración) y, al final, el controller.
5. **Seguridad:** `@PreAuthorize` en cada endpoint. La identidad sale del token, y lo que es de otra promotora responde 404. Uno público se añade a `SecurityConfig`,
   a `EndpointSecurityInventoryTest` y a [`docs/security.md`](docs/security.md).
6. **Swagger:** `@Tag` en el controller, `@Operation` y `@ApiResponse` en cada endpoint, y un ejemplo en las peticiones importantes.
7. **Documenta:** su `README.md` con la [plantilla](docs/engineering/module-checklist.md#plantilla-del-readme-de-módulo), su fila en [`docs/modules.md`](docs/modules.md), sus eventos y sus jobs.
8. **Regenera el grafo:** `./mvnw test -Dtest=ModulithTest -Dgresk.docs.update=true`.
9. **Repasa** [`module-checklist.md`](docs/engineering/module-checklist.md): dice cuándo está terminado.

## Crear una migración

1. Un fichero nuevo en `src/main/resources/db/migration`: `V<siguiente número>__descripcion.sql`. El primero libre está en [`docs/database.md`](docs/database.md#cómo-cambiar-el-esquema).
2. **Nunca edites una ya subida:** Flyway guarda su suma y la aplicación no arrancaría.
3. Escríbela para una base con datos: una columna obligatoria necesita un valor para las filas que ya existen.
4. Sigue las [normas](docs/database.md#normas): nombres de restricciones, índices en las claves foráneas, `TIMESTAMPTZ`, `CHECK` en los enums.
5. Cambia la entidad y ejecuta `./mvnw -B verify`. Actualiza en `docs/database.md` el número libre y el diagrama.

## Antes de subir

```bash
./mvnw -B verify
```

Necesita Java 21 y Docker en marcha. Más en [`docs/testing.md`](docs/testing.md).

## Checklist del pull request

- [ ] `./mvnw -B verify` pasa en local.
- [ ] Sigue las [convenciones](docs/engineering/conventions.md).
- [ ] Tests nuevos o cambiados para lo que cambia, también los caminos de error.
- [ ] Ninguna migración existente modificada.
- [ ] Si cambia la API, el frontend está actualizado o avisado.
- [ ] Variables nuevas en `.env.example`.
- [ ] La documentación dice lo que hace el código: README del módulo, página de [`docs/features`](docs/features/README.md) y [`CHANGELOG.md`](CHANGELOG.md).
- [ ] Sin secretos ni datos personales.

La CI tiene que estar en verde antes de fusionar.
