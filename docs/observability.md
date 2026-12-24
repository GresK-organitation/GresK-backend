# Observabilidad

Cómo saber qué está pasando en producción: logs, errores, métricas y salud. Cómo se activa cada cosa al desplegar está en [`deployment.md`](deployment.md).

## Seguir una petición

Cada petición lleva un `traceId`. Sale en la cabecera `X-Trace-Id`, en el cuerpo de los errores, en todas sus líneas de log y en Sentry. Si alguien enseña un error,
con ese código se encuentra todo lo que pasó. Los jobs también llevan el suyo.

## Logs

En local salen en texto. En `prod`, cada mensaje es una línea de JSON, que Render y cualquier otro servicio saben leer y filtrar:

| Campo | Qué lleva |
|---|---|
| `timestamp`, `level`, `message`, `logger` | Lo de siempre. La hora, en UTC |
| `module` | El módulo que escribe (`ticket`, `email`, `shared`…) |
| `traceId` | El de la petición o el job |
| `user` | Un seudónimo de la cuenta. No está si no hay sesión |
| `error`, `stackTrace` | El tipo de la excepción y su traza |

**Sin datos personales.** El código escribe ids, no personas, y antes de escribir se tapan los emails, los tokens y la llave de los enlaces compartidos. El seudónimo
son los 16 primeros caracteres del SHA-256 del id de la cuenta: siempre el mismo para la misma persona, y no dice quién es. Con acceso a la base de datos se calcula así:

```sql
SELECT left(encode(sha256(id::text::bytea), 'hex'), 16) FROM accounts WHERE email = 'persona@example.com';
```

## Errores: Sentry

Apagado mientras no haya `SENTRY_DSN` (backend) o `NEXT_PUBLIC_SENTRY_DSN` (frontend). El DSN no es secreto: solo permite enviar.

| | Backend | Frontend |
|---|---|---|
| Qué se manda | Las excepciones que nadie esperaba y los `ERROR` del log | Errores del navegador y del servidor de Next que no son de red ni un 4xx |
| Qué no se manda | Usuario, IP, cookies, cabeceras, cuerpo y parámetros de la petición | Lo mismo |
| Qué se tapa | Emails, tokens y enlaces compartidos | Lo mismo, y los ids de las direcciones |
| Versión | `gresk-backend@<versión del pom.xml>` | `gresk-frontend@<versión del package.json>` |

Lo hacen `SentryScrubber` aquí y `lib/monitoring` en el frontend, que además no descarga Sentry hasta el primer error. En el panel hay que activar también
«Prevent Storing of IP Addresses», porque la IP la ve el servidor de Sentry al recibir el envío.

## Métricas

`GET /actuator/prometheus`, en el formato de Prometheus. Entra una cuenta `ADMIN` o quien mande `Authorization: Bearer <METRICS_TOKEN>`. El token tiene al menos 32
caracteres, solo abre esa ruta y, si no se define, no existe.

| Métrica | Qué cuenta |
|---|---|
| `gresk_tickets_sold_total` | Entradas vendidas |
| `gresk_tickets_scanned_total` | Entradas validadas en la puerta |
| `gresk_accounts_registered_total{tipo}` | Cuentas nuevas: `fan` o `promotora` |
| `gresk_emails_processed_total{resultado}` | Correos clasificados o fallidos |
| `gresk_ai_errors_total{motivo}` | Fallos de Claude |
| `gresk_usecase_seconds{class,exception}` | Duración de los casos de uso clave: entrar, registrarse, comprar, escanear, abrir la venta, clasificar un correo, liquidar, PDF de contrato y los dos paneles |
| `http_server_requests_seconds` y las de la JVM, HikariCP y Resilience4j | Las que trae Spring Boot |

Los contadores empiezan de cero al reiniciar, y solo suman cuando la operación ha terminado bien. Para que un caso de uso nuevo se mida: `@Timed("gresk.usecase")` en su
`execute`. Los contadores de negocio van en `<módulo>/infrastructure/metrics`, para no tocar el caso de uso.

Para verlas hace falta un Prometheus que las recoja; el plan gratuito de Grafana Cloud sirve. Ejemplo:

```yaml
scrape_configs:
  - job_name: gresk
    scheme: https
    metrics_path: /actuator/prometheus
    authorization: { credentials_file: /etc/prometheus/gresk-token }
    static_configs: [{ targets: [api.gresk.es] }]
```

Las primeras alertas que merece la pena poner: más del 1 % de respuestas 5xx durante 5 minutos, `gresk_ai_errors_total` subiendo una hora seguida y ninguna entrada
escaneada con un concierto en marcha.

## Salud

| Ruta | Quién la ve | Para qué |
|---|---|---|
| `/actuator/health/liveness` | Cualquiera | La comprobación del proveedor. Si falla, reinicia |
| `/actuator/health/readiness` | Cualquiera | Si puede atender peticiones |
| `/actuator/health` | `ADMIN` | El detalle: base de datos, disco y cada servicio externo |

Un tercero caído da `DEGRADED`, con código 200, y no cuenta para `liveness` ni `readiness`: reiniciar GresK no arregla Cloudinary. Solo la base de datos o el disco dan
`DOWN` y 503.

| Indicador | Cómo lo sabe |
|---|---|
| `storage` (S3), `cloudinary`, `smtp`, `clamAv` | Los llama, con un tiempo límite corto |
| `externalApis` | Mira si el circuito de Claude, Gmail, Spotify y las demás API está abierto. No las llama |

`ObservabilityIT` comprueba quién entra, que los contadores cuentan y que un tercero caído no da un 503.
