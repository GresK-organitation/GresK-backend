# Módulo account

Responsabilidad: quién puede entrar en GresK y con qué rol. No guarda nada del perfil: eso es de `user` (fans) y de
`promoter` (promotoras).

## Funcionalidades

- **Fan:** se registra con su email, sus gustos y, si quiere, un avatar. Entra en el momento.
- **Promotora:** se registra con los datos de su empresa y un logo. No puede entrar hasta que un admin la aprueba.
- **Los dos:** entrar, mantener la sesión abierta, salir de este dispositivo o de todos.
- **Admin:** aprobar, suspender y reactivar cuentas, y listar fans y promotoras por ciudad y estado.

## Modelo de dominio

```mermaid
stateDiagram-v2
    [*] --> ACTIVE: registro de fan
    [*] --> PENDING: registro de promotora
    PENDING --> ACTIVE: un admin la aprueba
    ACTIVE --> SUSPENDED: un admin la suspende
    SUSPENDED --> ACTIVE: un admin la reactiva
```

- **`Account`** (agregado): email único, hash de la contraseña, roles y estado. Solo se suspende una cuenta activa y solo
  se activa una que no lo está. `DELETED` existe en el modelo, pero ningún caso de uso lleva a él.
- **`RefreshToken`**: una sesión en un dispositivo. Se guarda su hash, nunca su valor. Cada uno sirve una vez y al
  renovarlo sigue la misma familia; si uno gastado reaparece, se cierra la familia entera.
- **`PasswordPolicy`**: entre 10 y 72 caracteres, y nada fácil de adivinar.

## Casos de uso

| Caso de uso | Actor | Qué hace | Eventos que publica |
|---|---|---|---|
| `RegisterUserAccountUseCase` | Anónimo | Crea una cuenta de fan activa | `UserRegisteredEvent` |
| `RegisterPromoterAccountUseCase` | Anónimo | Crea una cuenta de promotora pendiente | `PromoterRegisteredEvent` |
| `CheckEmailUseCase` | Anónimo | Dice si un email está libre | — |
| `LoginUseCase` | Anónimo | Abre una sesión | — |
| `RefreshSessionUseCase` | Con cookie de sesión | Cambia el refresh token por otro | — |
| `LogoutUseCase` | Con sesión | Cierra una sesión o todas | — |
| `ActivateAccountUseCase` | Admin | Aprueba o reactiva una cuenta | — |
| `SuspendAccountUseCase` | Admin | Suspende una cuenta y cierra sus sesiones | — |
| `ListAccountsForAdminUseCase` | Admin | Lista fans o promotoras | — |
| `PurgeExpiredSessionsUseCase` | Job | Borra las sesiones caducadas | — |

## API REST

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/v1/auth/check-email` | Público | Si un email está libre |
| POST | `/api/v1/auth/register/user` | Público | Registrar un fan (multipart) |
| POST | `/api/v1/auth/register/promoter` | Público | Registrar una promotora (multipart) |
| POST | `/api/v1/auth/login` | Público | Entrar |
| POST | `/api/v1/auth/refresh` | Cookie | Renovar la sesión |
| POST | `/api/v1/auth/logout` | Cookie | Salir de este dispositivo |
| POST | `/api/v1/auth/logout-all` | Con sesión | Salir de todos |
| PATCH | `/api/v1/admin/account/{id}/approve` | ADMIN | Aprobar o reactivar |
| PATCH | `/api/v1/admin/promoter/{id}/active` | ADMIN | Lo mismo, con la ruta que usa el panel |
| PATCH | `/api/v1/admin/account/{id}/suspend` | ADMIN | Suspender |
| GET | `/api/v1/admin/users` | ADMIN | Listar fans, con `city`, `status`, `page` y `size` |
| GET | `/api/v1/admin/promoters` | ADMIN | Listar promotoras, con los mismos filtros |

## Integración con otros módulos

- **Ofrece** `AccountApi` (estado de una cuenta) y los eventos `UserRegisteredEvent` y `PromoterRegisteredEvent`.
- **Usa** la `api` de ningún módulo. Los listados de administración leen las tablas `users` y `promoters` (ver
  «Decisiones»).
- **No escucha** eventos.
- Cuenta las altas de fans y de promotoras ([métricas](../../../../../../../docs/observability.md#métricas)).

## Persistencia

`accounts` y `account_roles` (con `version`) y `refresh_tokens` (V2). El email es único en la base de datos: si dos
registros con el mismo llegan a la vez, el segundo recibe el mismo 409 que si llegara después.

## Adaptadores externos

- **Cloudinary**, para el avatar y el logo, a través de `ImageStoragePort`. Si falla la subida, el registro responde 502 y
  no se guarda nada.
- Variables: `JWT_SECRET`; en desarrollo (salvo con el perfil `demo`), `ADMIN_EMAIL` y `ADMIN_PASSWORD` crean la primera cuenta de administración.

## Jobs programados

`ExpiredSessionsJob`, cada noche a las 4:15 de Madrid, con ShedLock. Borra lo ya caducado: repetirlo no cambia nada.

## Tests

- Dominio y casos de uso con los puertos en memoria: `AccountTest`, `RefreshTokenTest`, `PasswordPolicyTest`,
  `RegisterAccountServicesTest`, `SessionServicesTest`, `AccountAdministrationServicesTest`.
- Web: `AuthControllerTest`, `AdminAccountControllerTest`.
- Integración con PostgreSQL: `RegistrationIT`, `AccountAdministrationIT`, `AuthSessionIT`.

```bash
./mvnw test -Dtest='com.gresk.modules.account.**'
```

## Decisiones y limitaciones conocidas

- **El registro es todo o nada.** La cuenta y el perfil se guardan en la misma transacción, con un listener síncrono. La
  imagen se sube antes, fuera de la transacción, y se borra si la transacción falla. Queda un caso sin cubrir: si el
  proceso se cae entre la subida y el guardado, esa imagen queda huérfana en Cloudinary, sin nadie que la enlace.
- **`check-email` dice si alguien tiene cuenta.** Riesgo aceptado, con 30 consultas por minuto e IP: ver
  [`docs/security.md`](../../../../../../../docs/security.md).
- **Los listados de administración unen `accounts` con las tablas de perfil.** Filtrar por estado y ciudad y paginar a la
  vez necesita un JOIN. Está aislado en `AccountDirectoryPersistenceAdapter` y es solo de lectura.
- **No hay** recuperación de contraseña, verificación del email ni baja de cuenta.
