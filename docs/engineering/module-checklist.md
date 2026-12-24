# Checklist de módulo terminado (Definition of Done)
Un módulo está terminado cuando cumple todo esto. Copia la lista en refactor-plan.md y marca cada punto.
## A. Estructura
- [ ] Paquetes según `conventions.md`; sin carpetas no estándar (`adapters`, `persitence`, `jpa`, `rest`, `handler`, `queries`, `service` en aplicación...).
- [ ] La ruta de cada fichero coincide con su declaración `package`.
- [ ] Los eventos que publica el módulo están en `api/event`.
- [ ] Casos de uso: interfaz `*UseCase` + implementación `*Service`.
- [ ] Sin código muerto: clases, métodos, DTOs y endpoints sin uso eliminados (comprobado en backend y frontend); sin código comentado.
- [ ] Sin clases duplicadas con otros módulos.
## B. Arquitectura hexagonal
- [ ] `domain` sin imports de Spring, JPA ni infraestructura.
- [ ] `application` sin imports de `infrastructure`.
- [ ] Controllers solo usan puertos de entrada; adaptadores implementan puertos de salida.
- [ ] `ArchitectureTest` en verde, sin excepciones para el módulo.
## C. Fronteras con otros módulos
- [ ] Paquete `api` con lo que otros módulos necesitan (interfaces `*Api`, records `*View`, eventos).
- [ ] Ningún otro módulo importa `domain`, `application` ni `infrastructure` de este; todos usan `api` o `shared.domain.id`.
- [ ] Este módulo solo usa la `api` de otros módulos y las declara en su `package-info.java`. `ModulithTest` en verde y diagramas de `docs/modules` al día.
- [ ] Sin SQL sobre tablas de otros módulos, salvo lo registrado en `CrossModuleSqlTest`.
## D. Persistencia
- [ ] `@Version` en todas las entidades mutables (con migración nueva).
- [ ] Sin `@Data`/`@Setter` en entidades; sin `FetchType.EAGER`; `Instant` para instantes.
- [ ] Consultas sin N+1 en los listados; índices para las consultas frecuentes.
- [ ] Sin `findAll()` sin paginar en datos que crecen.
## E. API REST
- [ ] `@Valid` en todos los `@RequestBody` y restricciones en los `*Request`.
- [ ] Códigos HTTP correctos (201 + Location, 204, 404, 409, 422).
- [ ] Listados paginados con límite.
- [ ] `@Tag`, `@Operation` y `@ApiResponse` en todos los endpoints, con ejemplos en los importantes.
## F. Errores
- [ ] Excepciones del módulo extienden las de `shared.domain.exception` y tienen código estable.
- [ ] Sin `@ControllerAdvice` propio; sin `catch` genéricos injustificados.
## G. Seguridad
- [ ] Cada endpoint con el rol correcto; acceso a recursos ajenos devuelve 404.
- [ ] Endpoints públicos justificados en `docs/security.md`.
## H. Eventos y jobs
- [ ] Listeners con el estilo estándar e idempotentes.
- [ ] Jobs con zona horaria explícita y ShedLock, y su fila en `docs/scheduled-jobs.md`.
## I. Tests
- [ ] Unitarios de todos los agregados y value objects con reglas.
- [ ] Unitarios de los casos de uso (puertos falsos), incluidos los caminos de error.
- [ ] `@WebMvcTest` de cada controller: validación, seguridad por rol y propietario, códigos HTTP.
- [ ] Al menos un `*IT` con Testcontainers del flujo principal del módulo y del adaptador de persistencia.
- [ ] Cobertura de `domain` + `application` del módulo ≥ 80 % (JaCoCo).
## J. Documentación
- [ ] `README.md` del módulo con la plantilla de abajo.
- [ ] Javadoc en puertos, API pública y casos de uso.
- [ ] Sus eventos, en `docs/domain-events.md`.
## Plantilla del README de módulo
```
# Módulo <nombre>
Responsabilidad: una frase con el problema de negocio que resuelve.
## Funcionalidades
Lista de lo que permite hacer, desde el punto de vista del usuario (fan, promotora o admin).
## Modelo de dominio
Agregados, value objects e invariantes (reglas que protege). Diagrama Mermaid si ayuda.
## Casos de uso
| Caso de uso | Actor | Qué hace | Eventos que publica |
## API REST
| Método | Ruta | Rol | Descripción |   (detalle completo en Swagger)
## Integración con otros módulos
API pública que ofrece; APIs de otros módulos que usa; eventos que escucha (síncrono o asíncrono).
## Persistencia
Tablas propias, migración donde se crean e índices relevantes.
## Adaptadores externos
Servicios de terceros, variables de entorno necesarias y comportamiento si fallan.
## Jobs programados
Qué hacen, cuándo y por qué son idempotentes.
## Tests
Qué está cubierto y cómo ejecutarlo.
## Decisiones y limitaciones conocidas
Qué se simplificó para el MVP y por qué.
```
