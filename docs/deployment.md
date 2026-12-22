# Despliegue

Lo que hay que preparar para que GresK funcione y sea seguro fuera de local. Las variables están explicadas en
[`.env.example`](../.env.example); el porqué de cada medida, en [`security.md`](security.md).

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

## Al publicar la versión que introduce las sesiones

1. Dominios propios y variables, como arriba.
2. Cambiar la comprobación de salud del proveedor a `/actuator/health/liveness`.
3. Publicar backend y frontend a la vez: el frontend anterior no sabe renovar la sesión y el nuevo necesita `/auth/refresh`.
4. Todo el mundo tendrá que volver a iniciar sesión una vez.
