# Despliegue

Lo que hay que preparar para que GresK funcione y sea seguro fuera de local. Las variables están explicadas en
[`.env.example`](../.env.example); el porqué de cada medida, en [`security.md`](security.md).

> GresK aún no tiene un entorno de producción con esta versión. Lo que sigue es lo que el código necesita; no hay despliegue automático: los workflows de GitHub
> prueban, no publican.

## Entornos

| | Local (`dev`) | Tests (`test`) | Producción (`prod`) |
|---|---|---|---|
| Base de datos | `docker compose up -d` | Testcontainers | PostgreSQL 15 gestionado, con copias |
| Datos | Referencia y ejemplo (`db/seed-dev`) | Referencia y dos promotoras de prueba | Solo referencia |
| Primer administrador | Con `ADMIN_EMAIL` y `ADMIN_PASSWORD` | Lo crea cada test | A mano ([`database.md`](database.md#datos-de-referencia-de-ejemplo-y-de-prueba)) |
| Swagger | Sí | Sí | No |
| Actuator | `health`, `info`, `metrics`, `flyway` | `health`, `info`, `metrics` | `health` |
| Jobs | Sí | No | Sí |
| Pago simulado | Sí | Sí | Solo con `GRESK_PAYMENTS_ALLOW_FAKE=true` |

El perfil se elige con `SPRING_PROFILES_ACTIVE`.

## Qué hace falta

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
| `MALWARE_SCAN_PROVIDER` | `clamav` |
| `SPRING_DATASOURCE_URL` | La URL JDBC completa, si la base no está en el mismo sitio |
| `S3_*`, `CLOUDINARY_*` | Las del almacenamiento de ficheros |
| `GRESK_PAYMENTS_ALLOW_FAKE` | `true`, solo si se acepta publicar con pagos simulados: **nadie paga de verdad**. Sin ella, no arranca |

En el frontend, `NEXT_PUBLIC_API_URL=https://api.gresk.es`.

`JWT_EXPIRATION_MS` ya no existe: si está definida, se ignora.

## Proxy e IP del cliente

El perfil `prod` lee `X-Forwarded-For` y `X-Forwarded-Proto` (`server.forward-headers-strategy: native`). Tomcat solo los cree
si la petición llega desde una red privada, para que nadie se invente su IP.

Si delante hay **dos** proxies y uno tiene IP pública (por ejemplo, un CDN), Tomcat tomará la de ese proxy y los límites por IP
contarán a mucha gente como una sola. Se arregla con `SERVER_TOMCAT_REMOTEIP_TRUSTED_PROXIES`, una expresión regular con sus
direcciones. Conviene comprobarlo al desplegar: `POST /auth/login` 31 veces en un minuto desde un sitio tiene que dar 429 ahí y no
desde otra red.

## Comprobación de salud

Usar `/actuator/health/liveness`. `/actuator/health` y el resto de Actuator exigen una cuenta `ADMIN`; en `prod`, además, solo se
expone `health`.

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

1. La CI está en verde en el commit que se va a publicar.
2. **Copia de la base de datos** (`pg_dump -Fc`), siempre que la versión traiga migraciones.
3. Variables nuevas puestas: comparar `.env.example` con la versión anterior.
4. Construir las imágenes y etiquetarlas con la versión, no solo `latest`: hace falta para volver atrás.
5. Publicar el **backend**. Flyway aplica las migraciones al arrancar, antes de aceptar peticiones. Al parar, la instancia vieja termina las que tenía en curso.
6. Esperar a que `/actuator/health/liveness` responda 200, y publicar el **frontend**.
7. Comprobar a mano: entrar, recargar sin perder la sesión, abrir un concierto y una producción.

Con varias instancias, los jobs se reparten solos, pero los límites de peticiones se cuentan en cada una y conectar una cuenta de Gmail o de calendario puede fallar si
la vuelta de Google cae en otra.

## Volver atrás

| Qué ha fallado | Qué hacer |
|---|---|
| El frontend | Publicar la imagen anterior. No toca datos |
| El backend, sin migraciones nuevas | Publicar la imagen anterior |
| El backend, con migraciones que solo añaden | Publicar la imagen anterior: Flyway ignora las que no conoce y Hibernate no se queja de tablas o columnas de más |
| El backend, con migraciones que borran o cambian columnas | La versión anterior no arrancará. Corregir con una migración nueva o restaurar la copia, perdiendo lo escrito desde entonces |

Flyway solo va hacia delante: no hay scripts para deshacer. Por eso una columna se quita en dos versiones: primero deja de usarse y en la siguiente se borra.

## Al publicar la versión que introduce las sesiones

1. Dominios propios y variables, como arriba.
2. Cambiar la comprobación de salud del proveedor a `/actuator/health/liveness`.
3. Publicar backend y frontend a la vez: el frontend anterior no sabe renovar la sesión y el nuevo necesita `/auth/refresh`.
4. Todo el mundo tendrá que volver a iniciar sesión una vez.
