# Clientes externos compartidos

Spotify, Bandsintown y MusicBrainz viven en `com.gresk.shared.infrastructure.<proveedor>`. Google Places solo lo usa `venue` y
vive en ese módulo, con la misma protección, igual que Google Calendar y Microsoft Graph en `agenda`, Gmail, Claude, Ollama y ClamAV en `email`, y los feeds de los medios en `trends`. Los módulos usan siempre
`SpotifyClient`, `BandsintownClient` y `MusicBrainzClient`; las interfaces Feign (`*ApiClient`) son un detalle interno,
porque son los `*Client` los que ponen reintento, circuit breaker y caché.

## Protección

| Proveedor | Conexión | Lectura | Reintento | Circuit breaker | Caché |
|---|---|---|---|---|---|
| Spotify | 2 s | 3 s | 1, tras 300 ms | 50 % de 10 llamadas (mínimo 5), abierto 60 s | Token hasta 1 min antes de caducar; canciones 1 h; búsqueda de artistas 15 min; canciones de un artista 6 h |
| Bandsintown | 2 s | 5 s | 1, tras 300 ms | Igual que Spotify | No: solo la usa un job que guarda la evolución |
| MusicBrainz | 2 s | 8 s | 1, tras 1 s, y como mucho 1 petición por segundo | 50 % de 6 llamadas (mínimo 3), abierto 5 min | No: el resultado se guarda en el perfil del artista |
| Google Places | 2 s | 3 s | 1, tras 300 ms | Igual que Spotify | No |
| Google Calendar | 2 s | 10 s | 1, tras 300 ms, salvo canjear el código OAuth y abrir un canal | Igual que Spotify | No |
| Microsoft Graph | 2 s | 10 s | Igual que Google Calendar | Igual que Spotify | No |
| Gmail | 3 s | 20 s | 2, tras 500 ms y 1 s, salvo enviar y canjear el código OAuth | Igual que Spotify | No |
| Claude | 3 s | 60 s | 1. Como mucho 50 llamadas por minuto | 50 % de 10 llamadas (mínimo 5), abierto 30 s | No |
| Ollama | 3 s | 60 s | 1 | No: si falla se pasa a Claude | No |
| ClamAV | 20 s | 20 s | No | No | No |
| Feeds de medios (RSS y Atom) | 3 s | 5 s, y 15 s en total | No: se vuelve a leer a los 30 minutos | No: cada medio es un servidor distinto | No |

- Los tiempos límite se cambian con `EXTERNAL_CONNECT_TIMEOUT_MS`, `EXTERNAL_READ_TIMEOUT_MS`, `SPOTIFY_READ_TIMEOUT_MS`,
  `BANDSINTOWN_READ_TIMEOUT_MS`, `MUSICBRAINZ_READ_TIMEOUT_MS`,
  `GOOGLE_PLACES_READ_TIMEOUT_MS` y `CALENDAR_READ_TIMEOUT_MS`. El resto está en `resilience4j`, `spring.http.client` y `gresk.email`, en `application.yml`.
- Se reintentan los 5xx, los tiempos agotados y los cortes de conexión. Un 429 no se reintenta, salvo en Gmail y Claude, pero cuenta para abrir el circuito.
- Un 4xx (por ejemplo, un artista que no existe) ni se reintenta ni cuenta como fallo del proveedor.
- Si Spotify rechaza el token con un 401, se pide otro y se repite la llamada una vez.
- Las cachés están en memoria, una por instancia, con 2.000 entradas como máximo. Los errores no se guardan.

## Qué pasa cuando un proveedor no responde

Ninguno es imprescindible: el usuario nunca recibe un error por su culpa, salvo cuando pide justo eso (conectar o sincronizar su
calendario, o enviar un correo).

| Dónde | Proveedor | Comportamiento degradado |
|---|---|---|
| Recomendaciones del panel de usuario | Spotify | Se devuelven las que se hayan podido resolver, o ninguna |
| Buscador de artistas de Spotify (promotora) | Spotify | Lista vacía; el artista se puede dar de alta a mano |
| Canción de cada artista en el radar | Spotify | La tarjeta sale sin canción |
| Buscador de salas (promotora) | Google Places | Solo salen las salas del catálogo; la sala se puede dar de alta a mano |
| Job de métricas de artistas | Spotify | Ese artista se queda sin foto de ese día; el job sigue con el siguiente |
| Job de tracción | Bandsintown | Ese artista se queda sin foto de ese día; el job sigue con el siguiente |
| Job de enriquecimiento de perfiles | MusicBrainz | El artista no se enriquece y se vuelve a intentar en la siguiente ejecución |
| Job de calendarios | Google Calendar, Graph | La cuenta queda en `ERROR` y se vuelve a intentar a los 15 minutos |
| Sincronizar ahora, conectar un calendario | Google Calendar, Graph | 502 `CALENDAR_PROVIDER_FAILED`; al conectar, la web enseña el error |
| Job de crónicas | Feeds de medios | Ese medio no se marca como leído y se vuelve a intentar a los 30 minutos; los demás siguen |
| Leer Gmail | Gmail | Queda el fallo en la cuenta y se lee desde el mismo punto a los 15 minutos |
| Enviar un correo o aprobar un borrador | Gmail | Error a la promotora; el borrador vuelve a revisión |
| Clasificar un correo | Claude, Ollama | Se ve con lo que digan las reglas y se vuelve a intentar; al tercer fallo se avisa a la promotora |
| Resumir una negociación | Claude | Se queda el resumen anterior |
| Revisar un fichero | ClamAV | No se da por bueno: el de un correo se pide otra vez y el que se sube da error |

Cuando uno falla se ve en `/actuator/health`, sin dar por caída la aplicación ([`observability.md`](../observability.md#salud)).

Los tests están en `ExternalClientsTest`, `CalendarAdaptersTest`, `GmailAdaptersTest` y `ClaudeAdaptersTest`, con WireMock y la configuración real de `application.yml`.
