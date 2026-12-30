# Tests

```bash
./mvnw -B verify
```

Compila, pasa todos los tests y comprueba la cobertura. Necesita **Java 21** y **Docker en marcha**, pero no un `.env` ni una base de datos. Es lo mismo que ejecuta la CI.

## Tipos

| Tipo | Nombre | Qué cubre | Con qué |
|---|---|---|---|
| Dominio | `*Test` | Reglas, estados y cálculos de cada agregado | JUnit 5 y AssertJ, sin Spring |
| Casos de uso | `*Test` | El orden de los pasos y los caminos de error | Puertos falsos en memoria |
| Web | `*Test` con `@WebSliceTest` | Validación, rol, códigos HTTP y formato de los errores | `@WebMvcTest` con la seguridad de verdad |
| Clientes externos | `*Test` | Reintentos, tiempos límite y respuestas raras | WireMock y la configuración real de `application.yml` |
| Arquitectura | `*Test` en `architecture/` | Las [reglas de dependencia](architecture.md#reglas-y-cómo-se-comprueban), los eventos, los jobs, la seguridad y la documentación | ArchUnit y Spring Modulith |
| Integración | `*IT` | Flujos completos por HTTP, SQL, concurrencia y migraciones | Contexto entero y PostgreSQL con Testcontainers |

## Ejecutarlos por partes

| Qué | Comando |
|---|---|
| Solo los rápidos, sin Docker | `./mvnw test` |
| Una clase | `./mvnw test -Dtest=TicketTest` |
| Las reglas de arquitectura | `./mvnw test -Dtest='com.gresk.architecture.*'` |
| Un test de integración | `./mvnw verify -Dtest=Ninguno -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=OpenApiIT -Djacoco.skip=true` |
| Los diagramas de módulos, cuando cambian | `./mvnw test -Dtest=ModulithTest -Dgresk.docs.update=true` |

Si Maven usa otro Java: `JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw -B verify` en macOS.

## Integración

Extienden [`AbstractIntegrationTest`](../src/test/java/com/gresk/support/AbstractIntegrationTest.java):

- **Un PostgreSQL 15** para todas las clases, que Testcontainers arranca y borra. Flyway le aplica las migraciones reales.
- **La base no se vacía entre tests:** cada uno crea sus datos y no da por hecho que las tablas estén vacías.
- **Ningún servicio externo de verdad:** WireMock y GreenMail para los que tienen dirección configurable, y dobles para el resto.
- **La demo tiene su propia base:** `DemoSeedIT` lanza el script de reinicio y abre las pantallas principales con sus datos.
- **Los jobs están apagados** (`gresk.scheduling.enabled=false`): el test llama al caso de uso.

## Cobertura

JaCoCo junta los unitarios y los de integración en `target/site/jacoco/index.html`. El build falla por debajo de estos mínimos de líneas:

| Dónde | Mínimo |
|---|---|
| Todo el proyecto | 70 % |
| Cada paquete de `domain` y `application` | 80 % |

La CI publica el informe de cada ejecución como `cobertura-jacoco`, en la página de la ejecución en GitHub Actions.

## Qué no cubren

- **La web.** Tiene sus propios tests y recorridos con navegador contra este backend ([repositorio del frontend](https://github.com/GresK-organitation/GresK-frontend)).
- **Los servicios externos de verdad.** Se prueba cómo se habla con ellos, no que respondan.
- **La carga.** No hay pruebas de rendimiento.

`scripts/smoke_test.sh` recorre los flujos principales contra un servidor local. Es una ayuda manual: no está en la CI, y su cabecera dice qué comprobaciones se han
quedado antiguas.

## Escribir uno

1. Empieza por el dominio: es donde están las reglas y no necesita nada.
2. Un caso de uso se prueba con puertos falsos; mejor uno en memoria que muchos `when(...)`.
3. Por cada endpoint, un test web: datos no válidos, sin sesión, con otro rol y lo que es de otra promotora.
4. Un `*IT` para el flujo principal y para cualquier SQL propio o bloqueo.
5. El nombre dice la condición y el resultado: `metodo_condicion_resultado` o `@DisplayName` en español.
