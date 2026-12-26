# Despliegue

Lo que hay que preparar para que GresK funcione y sea seguro fuera de local. Las variables están explicadas en
[`.env.example`](../.env.example); el porqué de cada medida, en [`security.md`](security.md).

El despliegue elegido es **la web en Vercel y la API en Render** ([ADR-008](adr/ADR-008-despliegue-vercel-render.md)). Está preparado, pero nadie ha creado aún las cuentas:
hasta entonces, los workflows prueban y no publican. Las imágenes de Docker sirven para cualquier otro proveedor.

- **Ponerlo en marcha la primera vez:** [paso a paso](#ponerlo-en-marcha).
- **Publicar una versión:** [subir la versión y llevarla a `main`](#publicar-una-versión).
- **Copias y restauración:** [`copia-base.sh` y `restaurar-base.sh`](#copias-de-la-base-de-datos).
- **Enseñar GresK:** [la demo y su script de reinicio](#la-demo).

## Entornos

| | Local (`dev`) | Tests (`test`) | Producción (`prod`) |
|---|---|---|---|
| Base de datos | `docker compose up -d` | Testcontainers | PostgreSQL 15 gestionado, con copias |
| Datos | Referencia y ejemplo (`db/seed-dev`) | Referencia y dos promotoras de prueba | Solo referencia |
| Primer administrador | Con `ADMIN_EMAIL` y `ADMIN_PASSWORD` | Lo crea cada test | A mano ([`database.md`](database.md#datos-de-referencia-de-ejemplo-y-de-prueba)) |
| Swagger | Sí | Sí | No |
| Actuator | `health`, `info`, `metrics`, `prometheus`, `flyway` | `health`, `info`, `metrics`, `prometheus` | `health`, `prometheus` |
| Logs | Texto | Texto | JSON ([`observability.md`](observability.md#logs)) |
| Jobs | Sí | No | Sí |
| Pago simulado | Sí | Sí | Solo con `GRESK_PAYMENTS_ALLOW_FAKE=true` |

El perfil se elige con `SPRING_PROFILES_ACTIVE`.

## Ponerlo en marcha

Una vez, y en este orden. `gresk.es` es un ejemplo: donde aparezca, va el dominio de verdad.

### 1. Ficheros y copias

1. En Cloudflare R2, AWS S3 o similar, crear **dos** buckets privados: uno para los ficheros y otro para las copias, cada uno con su propia clave.
2. En el de copias, poner una regla que borre lo que tenga más de 30 días.

### 2. Render: la API

1. En [render.com](https://render.com), crear la cuenta, añadir una tarjeta y conectar GitHub con acceso a `GresK-backend`.
2. **New > Blueprint**, elegir el repositorio y la rama `main`. Lee [`render.yaml`](../render.yaml) y crea cuatro cosas: la API, el antivirus, la base de datos y la copia diaria.
3. Rellenar lo que pide. Está explicado en [las variables](#variables-que-no-pueden-faltar-en-producción). Los cuatro secretos propios los genera Render.
4. En `gresk-api` > **Settings > Custom Domains**, añadir `api.gresk.es`. Render enseña el registro que hay que poner en el DNS.
5. Apuntar el id del servicio (`srv-…`, está en su dirección) y crear una clave en **Account Settings > API Keys**.

`render.yaml` tiene que estar en `main`: hay que llevar `dev` a `main` antes. Los workflows no publican nada mientras no existan las variables del paso 5.

### 3. Vercel: la web

1. En [vercel.com](https://vercel.com), crear la cuenta e importar `GresK-frontend`. El plan gratuito no permite uso comercial: hace falta el Pro.
2. En **Settings > Environment Variables**, para *Production*:

   | Variable | Valor |
   |---|---|
   | `NEXT_PUBLIC_API_URL` | `https://api.gresk.es` |
   | `NEXT_PUBLIC_SITE_URL` | `https://gresk.es` |
   | `LANDING_SURVEY_WEBHOOK_URL` | La de Google Sheets. Sin ella, la encuesta responde 503 |
   | `NEXT_PUBLIC_SENTRY_DSN` | La del paso 4. Opcional |
   | `NEXT_PUBLIC_PLAUSIBLE_DOMAIN`, `NEXT_PUBLIC_MAPBOX_TOKEN` | Opcionales |

3. En **Settings > Domains**, añadir `gresk.es` y `www.gresk.es`. Vercel enseña los registros del DNS.
4. Apuntar el *Team ID* (**Settings > General** del equipo) y el *Project ID* (**Settings > General** del proyecto), y crear un token en **Account Settings > Tokens**.

### 4. Sentry

1. En [sentry.io](https://sentry.io), crear la organización con los datos en la **Unión Europea** (después no se puede cambiar) y dos proyectos: uno de Spring Boot y otro de Next.js.
2. En **Settings > Security & Privacy**, activar «Prevent Storing of IP Addresses».
3. Copiar el DSN de cada uno: el primero va en `SENTRY_DSN` de Render y el segundo en `NEXT_PUBLIC_SENTRY_DSN` de Vercel.

### 5. DNS

En el proveedor del dominio, los registros que hayan enseñado Vercel y Render. Normalmente:

| Nombre | Tipo | Apunta a |
|---|---|---|
| `gresk.es` | `A` | Vercel |
| `www` | `CNAME` | Vercel |
| `api` | `CNAME` | `gresk-api.onrender.com` |

Tarda entre minutos y unas horas. El certificado HTTPS lo ponen ellos.

### 6. GitHub

En cada repositorio, **Settings > Secrets and variables > Actions**:

| Repositorio | Variables | Secretos |
|---|---|---|
| `GresK-backend` | `RENDER_SERVICE_ID_PRODUCTION` | `RENDER_API_KEY` |
| `GresK-frontend` | `VERCEL_ORG_ID`, `VERCEL_PROJECT_ID` | `VERCEL_TOKEN` |

Y en **Settings > Environments > production**, pedir la aprobación de una persona si se quiere confirmar cada despliegue.

### 7. Primera publicación

1. En **Actions > Despliegue > Run workflow**, con la rama `main`: primero el backend y después el frontend.
2. Crear el primer administrador ([`database.md`](database.md#datos-de-referencia-de-ejemplo-y-de-prueba)).
3. Las comprobaciones de [publicar una versión](#publicar-una-versión) y la de la [IP del cliente](#proxy-e-ip-del-cliente).
4. Lanzar a mano la copia (`gresk-copia-diaria` > **Trigger Run**) y [restaurarla](#restaurar) en una base aparte.

### Cuánto cuesta

Precios de Render y Vercel consultados en diciembre de 2026, sin impuestos.

| Qué | Plan | Al mes |
|---|---|---|
| API | `1c-2g`, no se duerme | 25 $ |
| Antivirus | `1c-2g` | 25 $ |
| Base de datos | `0.5c-1g` y 10 GB | 22 $ |
| Copia diaria | Por minutos | Menos de 1 $ |
| Web | Vercel Pro, una persona | 20 $ |

Sentry, R2 y Grafana Cloud tienen un plan gratuito que basta para empezar.

## Qué hace falta en otro proveedor

- **PostgreSQL 15.** El esquema lo crea Flyway al arrancar.
- **Dos servicios:** el backend (puerto 8080) y el frontend (puerto 3000), cada uno con su imagen, detrás de un proxy con HTTPS.
- **Almacenamiento S3 o compatible y ClamAV** para contratos, facturas y adjuntos, y **Cloudinary** para las imágenes.
- El resto de servicios es opcional: sin sus claves, la aplicación arranca y esa función no va.

## Dominios

La sesión depende de una cookie `SameSite=Lax` del dominio de la API. El navegador solo la manda si la página y la API están
en el **mismo sitio**, es decir, comparten dominio registrado:

| Frontend | API | ¿Se conserva la sesión? |
|---|---|---|
| `http://localhost:3000` | `http://localhost:8080` | Sí |
| `https://gresk.es` | `https://api.gresk.es` | Sí |
| `https://algo.vercel.app` | `https://algo.onrender.com` | **No**: se puede entrar, pero se pierde al recargar y a los 15 minutos |

Las vistas previas de Vercel tampoco la conservan. Hay que poner los dominios propios **antes** de publicar esta versión.

Safari no guarda cookies `Secure` de `http://localhost`: para desarrollar con él, `REFRESH_TOKEN_COOKIE_SECURE=false`. Nunca
fuera de local.

## Variables que no pueden faltar en producción

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `JWT_SECRET` | Nuevo, de 32 bytes o más: `openssl rand -base64 48` |
| `POSTGRES_PASSWORD` | Nueva |
| `GRESK_CORS_ALLOWED_ORIGINS` | `https://gresk.es`. Sin ella solo se admite `localhost` y la web no puede llamar a la API |
| `FRONTEND_PUBLIC_URL`, `APP_BASE_URL` | `https://gresk.es` y `https://api.gresk.es` |
| `EMAIL_TOKEN_ENCRYPTION_KEY`, `CALENDAR_TOKEN_ENCRYPTION_KEY` | Una para cada una: `openssl rand -base64 32` |
| `GMAIL_PUBSUB_AUDIENCE`, `GMAIL_PUBSUB_SERVICE_ACCOUNT` | Las de la suscripción push, con la autenticación activada en Google Cloud |
| `MALWARE_SCAN_PROVIDER` | `clamav`, con `CLAMAV_HOST` y `CLAMAV_PORT` |
| `POSTGRES_HOST`, `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER` | Dónde está la base. O la URL JDBC completa en `SPRING_DATASOURCE_URL`, que manda sobre las tres primeras |
| `S3_*`, `CLOUDINARY_*` | Las del almacenamiento de ficheros |
| `GRESK_PAYMENTS_ALLOW_FAKE` | `true`, solo si se acepta publicar con pagos simulados: **nadie paga de verdad**. Sin ella, no arranca |

Conviene poner también `SENTRY_DSN`, `SENTRY_ENVIRONMENT` y `METRICS_TOKEN` ([`observability.md`](observability.md)). En Render, `render.yaml` ya pone las de la base, el antivirus y los secretos.

En el frontend no pueden faltar `NEXT_PUBLIC_API_URL`, `NEXT_PUBLIC_SITE_URL` ni `LANDING_SURVEY_WEBHOOK_URL`.

`JWT_EXPIRATION_MS` ya no existe: si está definida, se ignora.

## Proxy e IP del cliente

El perfil `prod` lee `X-Forwarded-For` y `X-Forwarded-Proto` (`server.forward-headers-strategy: native`). Tomcat solo los cree
si la petición llega desde una red privada, para que nadie se invente su IP.

Si delante hay **dos** proxies y uno tiene IP pública (por ejemplo, un CDN), Tomcat tomará la de ese proxy y los límites por IP
contarán a mucha gente como una sola. Se arregla con `SERVER_TOMCAT_REMOTEIP_TRUSTED_PROXIES`, una expresión regular con sus
direcciones. **En Render hay que mirarlo la primera vez,** porque pone Cloudflare delante. Conviene comprobarlo al desplegar: `POST /auth/login` 31 veces en un minuto desde un sitio tiene que dar 429 ahí y no
desde otra red.

## Comprobación de salud

Usar `/actuator/health/liveness`. `/actuator/health` y el resto de Actuator exigen una cuenta `ADMIN`; en `prod`, además, solo se
expone `health` y `prometheus`. Qué mira cada una, en [`observability.md`](observability.md#salud).

## Imágenes de Docker

```bash
docker build -t gresk-backend .
```

Compila dentro del contenedor, sin pasar los tests, y deja solo un JRE 21 con un usuario sin privilegios. Usa hasta el 75 % de la memoria que se le dé. Para arrancarla:

```bash
docker run -p 8080:8080 --env-file .env -e SPRING_PROFILES_ACTIVE=prod -e SPRING_DATASOURCE_URL=jdbc:postgresql://servidor:5432/gresk_db gresk-backend
```

La del frontend se construye en su repositorio. Las `NEXT_PUBLIC_*` se fijan **al compilar**, así que hace falta una imagen por entorno:

```bash
docker build --build-arg NEXT_PUBLIC_API_URL=https://api.gresk.es --build-arg NEXT_PUBLIC_SITE_URL=https://gresk.es -t gresk-frontend .
```

## Publicar una versión

Las versiones siguen [semver](https://semver.org/lang/es/): `0.2.0` si añade algo, `0.1.1` si solo corrige. Cada una sale de `main` y lleva su etiqueta.

1. En `dev`, subir la versión del `pom.xml` (y la del `package.json` en el frontend) y pasar lo de «Sin publicar» del `CHANGELOG.md` a esa versión.
2. Variables nuevas puestas: comparar `.env.example` con la versión anterior.
3. **Copia de la base de datos** a mano, siempre que la versión traiga migraciones.
4. Llevar `dev` a `main` en el **backend**. Al pasar los tests, [`deploy.yml`](../.github/workflows/deploy.yml) la publica en Render, espera a que esté en marcha y crea la etiqueta `v0.2.0`.
   Flyway aplica las migraciones al arrancar, antes de aceptar peticiones. Al parar, la instancia vieja termina las que tenía en curso.
5. Cuando haya terminado, lo mismo en el **frontend**.
6. Comprobar a mano: entrar, recargar sin perder la sesión, abrir un concierto y una producción.

Si la versión ya tiene etiqueta de otro commit, el despliegue se para antes de publicar: falta el paso 1. Si Render no consigue arrancar la nueva, deja en marcha la anterior y el
workflow sale en rojo, sin etiqueta. En otro proveedor, los pasos 4 y 5 son publicar cada imagen, etiquetada con su versión.

Con varias instancias, los jobs se reparten solos, pero los límites de peticiones se cuentan en cada una y conectar una cuenta de Gmail o de calendario puede fallar si
la vuelta de Google cae en otra.

## Volver atrás

| Qué ha fallado | Qué hacer |
|---|---|
| El frontend | En Vercel, **Deployments > … > Instant Rollback**. No toca datos |
| El backend, sin migraciones nuevas | En Render, **Events > Rollback** en el despliegue anterior |
| El backend, con migraciones que solo añaden | Lo mismo: Flyway ignora las que no conoce y Hibernate no se queja de tablas o columnas de más |
| El backend, con migraciones que borran o cambian columnas | La versión anterior no arrancará. Corregir con una migración nueva o restaurar la copia, perdiendo lo escrito desde entonces |

Flyway solo va hacia delante: no hay scripts para deshacer. Por eso una columna se quita en dos versiones: primero deja de usarse y en la siguiente se borra.

## Copias de la base de datos

Hay dos, porque sirven para cosas distintas:

| | Para qué | Cuánto se guarda | Quién la hace |
|---|---|---|---|
| Recuperación a un momento concreto | Un borrado por error de hace un rato | 3 días (7 con el plan Pro de Render) | Render, sin hacer nada |
| Copia diaria | Lo que se descubre tarde, o quedarse sin cuenta de Render | 30 días, en un bucket de otro proveedor | `gresk-copia-diaria`, a las 3:30 UTC |

### Copiar

[`copia-base.sh`](../scripts/copias/copia-base.sh) hace la copia, comprueba que se puede leer y, si tiene bucket, la sube. Con otra versión de PostgreSQL se niega a seguir:
por eso va en una imagen con las herramientas de la 15.

```bash
docker build -t gresk-copias scripts/copias
```

```bash
docker run --rm -v "$PWD/copias:/copias" -e PGHOST=servidor -e PGUSER=gresk -e PGPASSWORD -e PGDATABASE=gresk gresk-copias copia-base.sh /copias
```

### Restaurar

[`restaurar-base.sh`](../scripts/copias/restaurar-base.sh) **solo crea bases nuevas**: nunca escribe en la que está en uso.

```bash
docker run --rm -v "$PWD/copias:/copias" -e PGHOST=servidor -e PGUSER=gresk -e PGPASSWORD gresk-copias restaurar-base.sh /copias/<fichero>.dump gresk_restaurada
```

1. Restaurar y mirar el recuento de cuentas y entradas que enseña al terminar.
2. Parar la API, para que nadie escriba mientras tanto.
3. Cambiar `POSTGRES_DB` a la base nueva y arrancar. La anterior se queda como está hasta que se compruebe todo.

Una copia que nadie ha restaurado no es una copia. **Hay que probarlo cada tres meses**, en una base aparte. Probado el 2026-12-24 con bases de usar y tirar: copia, subida a un
almacenamiento S3, restauración de las 128 tablas, y rechazo de un fichero roto y de una base que ya existe.

Los ficheros (contratos, facturas, adjuntos) están en el bucket y no entran en esta copia: hay que activar el versionado del bucket.

## La demo

Un GresK lleno para enseñarlo: 8 salas reales de Barcelona, 3 promotoras, 12 artistas y 19 conciertos entre pasados y futuros, con más de 10.000 entradas y 700 valoraciones. Un concierto está
completo, de la reserva a la liquidación. Salvo las salas, **todo es inventado**: personas, empresas, artistas, correos e importes.

| Cuenta | Qué enseña |
|---|---|
| Promotora, *Marea Alta Concerts* | Producciones en cada etapa, un concierto esta noche, contratos, riders, gastos, una gira con un hotel por repartir, una negociación por correo y borradores por revisar |
| Fan, *Júlia Serrat* | Nueve conciertos vividos, pasaporte de nivel Oro, ADN musical, diario, listas y entrada para hoy |
| Admin | Una promotora por aprobar |

Los correos y contraseñas están en `.env.demo`, que no se sube a git: el repositorio es público.

### Prepararla en local

Con lo del [arranque](../README.md#arranque) y el cliente de PostgreSQL (`psql`) instalado en el ordenador:

1. Copiar [`.env.demo.example`](../.env.demo.example) a `.env.demo` y rellenarlo.
2. Crear la base, con las variables del `.env`:

   ```bash
   docker compose exec postgres sh -c 'createdb -U "$POSTGRES_USER" gresk_demo'
   ```

3. Arrancar el backend con ella, para que cree las tablas. El perfil `demo` quita los datos de ejemplo de `dev`:

   ```bash
   POSTGRES_DB=gresk_demo SPRING_PROFILES_ACTIVE=dev,demo ./mvnw spring-boot:run
   ```

4. Ponerle los datos. `--marcar` solo hace falta esta vez:

   ```bash
   scripts/demo/reiniciar-demo.sh gresk_demo --marcar
   ```

### Antes de cada presentación

```bash
scripts/demo/reiniciar-demo.sh gresk_demo
```

Tarda unos cinco segundos. **Borra todo lo de esa base** y la deja como el primer día, con las fechas contadas desde hoy: siempre hay un concierto esta noche. Se puede lanzar con el backend en marcha. Quien tuviera la
sesión abierta tiene que volver a entrar.

No puede borrar otra base por error: no tiene ninguna por defecto, y se niega si el nombre no lleva `demo` o si la base no está marcada. Solo se puede marcar una sin ninguna cuenta.

### Publicada

Es un servicio aparte, con su propia base. Puede hacer también de *staging*, porque recibe lo que se sube a `dev`:

1. En Render, crear una base `gresk_demo` y un servicio web con la rama `dev`, el plan `1c-2g` y las variables de `gresk-api` en `render.yaml`. Van con el perfil `prod`, `SENTRY_ENVIRONMENT=staging` y un dominio propio,
   como `api-demo.gresk.es`. **Sin `MAIL_*` ni Gmail**, para que no salga ningún correo.
2. En GitHub, la variable `RENDER_SERVICE_ID_STAGING`; en el frontend, `VERCEL_STAGING_DOMAIN` (`demo.gresk.es`) y las variables de *Preview* en Vercel.
3. Para reiniciarla desde un ordenador, añadir su IP al acceso de la base en Render y poner en `.env.demo` los datos de la conexión externa, con `PGSSLMODE='require'`.

No enseña: subir y abrir ficheros que no se hayan subido antes (los contratos no llevan PDF firmado y el dosier solo tiene fotos) ni enviar correos.

## Al publicar la versión que introduce las sesiones

1. Dominios propios y variables, como arriba.
2. Cambiar la comprobación de salud del proveedor a `/actuator/health/liveness`.
3. Publicar backend y frontend a la vez: el frontend anterior no sabe renovar la sesión y el nuevo necesita `/auth/refresh`.
4. Todo el mundo tendrá que volver a iniciar sesión una vez.
