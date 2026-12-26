# Módulo passport

Responsabilidad: el pasaporte de cada fan. Guarda un sello por concierto al que ha entrado, calcula su nivel y sus insignias, y gestiona
el acceso anticipado que las promotoras dan a los niveles altos.

## Funcionalidades

- Sellar el pasaporte cuando se escanea una entrada en la puerta.
- Subir o bajar de nivel según los sellos activos y ganar insignias.
- Retirar un sello por fraude o una disputa.
- Configurar y canjear el acceso anticipado de un evento.

## Modelo de dominio

- **`DigitalPassport`** (agregado): el nivel de un fan. Se guarda con el primer sello; antes es Bronce y está vacío.
- **`Stamp`** (agregado): un concierto al que se ha ido, uno por entrada. `ACTIVE` → `REVOKED`. `StampArtwork` es una foto fija del
  concierto: si después se edita, el sello no cambia.
- `CulturalBadge`: una insignia. No se pierde aunque se retiren sellos.
- **`EarlyAccessConfig`**: nivel mínimo y cupo de un evento. `EarlyAccessRedemption`: quién lo ha canjeado.

| Nivel | Sellos activos | | Insignia | Cómo se gana |
|---|---|---|---|---|
| Bronce | 0 | | `FIRST_CONCERT` | Primer sello |
| Plata | 3 | | `LOCAL_GUARDIAN` | 3 conciertos con aforo de 300 o menos |
| Oro | 8 | | `NOMAD` | Conciertos en 3 ciudades |
| Platino | 15 | | `EARLY_DISCOVERER` | Ver a un artista pequeño descubierto antes en Explora |

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `RegisterCheckInUseCase` | Sistema | Pone el sello, ajusta el nivel y da insignias | `StampEarnedEvent` |
| `GetPassportUseCase` | Fan | Consulta su pasaporte | — |
| `RevokeStampUseCase` | Administrador | Retira un sello | — |
| `ConfigureEarlyAccessUseCase` | Promotora | Configura el acceso anticipado | — |
| `GetEarlyAccessUseCase` | Cualquiera | Lo consulta | — |
| `RedeemEarlyAccessUseCase` | Fan | Lo canjea | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/users/me/passport` | Con sesión | Nivel, sellos activos e insignias ganadas |
| POST | `/api/v1/passport/stamps/{stampId}/revoke` | ADMIN | Retirar un sello |
| GET | `/api/v1/events/{eventId}/early-access` | Público | Consultar; con sesión, si ya lo he canjeado |
| PUT | `/api/v1/events/{eventId}/early-access` | PROMOTER | Configurar; 404 si el evento es de otra |
| POST | `/api/v1/events/{eventId}/early-access/redeem` | Con sesión | Canjear |

## Integración con otros módulos

- Escucha `TicketUsedEvent` (`ticket`), después de confirmar el escaneo y en segundo plano: si el pasaporte falla, la entrada sigue
  siendo válida.
- Usa `EventApi` (datos del concierto y de quién es) y lee con SQL los descubrimientos de Explora (`EarlyDiscoveryAdapter`).
- Implementa `EarlyAccessProvider` (`ticket`): si alguien puede comprar en venta anticipada.
- Publica `StampEarnedEvent`, que hoy no escucha nadie. No ofrece más `api`. `discovery` lee `passport_stamps` con SQL de solo lectura.

## Persistencia

`digital_passports`, `passport_stamps`, `cultural_badges`, `early_access_configs` y `early_access_redemptions` (V5).

| Garantía | Cómo |
|---|---|
| Un sello por entrada | `passport_stamps.ticket_id` único; repetir el evento no hace nada |
| Una insignia de cada tipo | `uq_cultural_badges_user_badge_type` |
| Un canje por persona y evento | `uq_early_access_redemptions_user_event`; el segundo responde 409 |
| No pasarse del cupo | Los canjes de un evento van de uno en uno (se bloquea su configuración) |
| El nivel cuenta todos los sellos | Los sellos de una persona van de uno en uno (`UserTurnPort`) |

## Adaptadores externos

Ninguno. La dirección del cartel la da `ImageUrlResolverPort` (`shared`).

## Jobs programados

Ninguno.

## Tests

- Dominio: `LoyaltyLevelTest`, `DigitalPassportTest`, `StampTest` y `EarlyAccessConfigTest`.
- Casos de uso con los puertos en memoria: `PassportServicesTest`. Evento: `PassportModuleEventListenerTest`.
- Web: `PassportControllerTest`.
- Integración con PostgreSQL, con sellos y canjes simultáneos: `PassportIT`. El recorrido desde el escaneo: `TicketPurchaseAndScanIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.passport.**'
```

## Decisiones y limitaciones conocidas

- **Mientras el acceso anticipado está activo solo compra quien lo ha canjeado.** No se abre solo a una hora: lo desactiva la promotora.
- **Si falla el sello se reintenta** cada hora durante dos días: ver [`docs/domain-events.md`](../../../../../../../docs/domain-events.md).
- **Los sellos no van paginados**: son los conciertos a los que ha ido una persona, y la app los enseña todos juntos.
- **Las tablas no tienen claves ajenas** a usuarios, entradas ni eventos: borrar uno de ellos deja el sello.
