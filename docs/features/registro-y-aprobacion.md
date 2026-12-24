# Registro y aprobación de promotora

Un fan se registra y entra en el momento. Una promotora se registra y espera a que un administrador la apruebe.

```mermaid
sequenceDiagram
    actor P as Promotora
    actor A as Admin
    participant API as account
    participant IMG as Cloudinary
    participant PR as promoter
    participant DB as PostgreSQL
    P->>API: POST /auth/register/promoter (datos y logo)
    API->>API: email libre y contraseña válida
    API->>IMG: subir el logo
    rect rgba(128, 128, 128, 0.15)
        Note over API,DB: Una sola transacción
        API->>DB: cuenta en PENDING
        API->>PR: PromoterRegisteredEvent (síncrono)
        PR->>DB: perfil de la promotora
    end
    API-->>P: 201
    P->>API: POST /auth/login
    API-->>P: 403 ACCOUNT_PENDING_APPROVAL
    A->>API: PATCH /admin/account/{id}/approve
    API->>DB: cuenta en ACTIVE
    P->>API: POST /auth/login
    API-->>P: access token y cookie con el refresh token
```

## Módulos

- [`account`](../../src/main/java/com/gresk/modules/account/README.md): cuentas, contraseñas, sesiones y aprobación.
- [`promoter`](../../src/main/java/com/gresk/modules/promoter/README.md): crea el perfil de la promotora al registrarse.
- [`user`](../../src/main/java/com/gresk/modules/user/README.md): crea el perfil del fan al registrarse.

## Endpoints

Todos cuelgan de `/api/v1`.

| Ruta | Quién | Qué hace |
|---|---|---|
| `POST /auth/register/user` | Cualquiera | Registrar un fan |
| `POST /auth/register/promoter` | Cualquiera | Registrar una promotora |
| `GET /auth/check-email` | Cualquiera | Comprobar si un email está libre |
| `POST /auth/login` | Cualquiera | Iniciar sesión |
| `POST /auth/refresh` | Cualquiera | Renovar la sesión |
| `POST /auth/logout` | Cualquiera | Cerrar la sesión de este dispositivo |
| `POST /auth/logout-all` | Con sesión | Cerrar la sesión en todos los dispositivos |
| `GET /admin/promoters` | Admin | Listar promotoras |
| `GET /admin/users` | Admin | Listar fans |
| `PATCH /admin/account/{id}/approve` | Admin | Aprobar o reactivar una cuenta |
| `PATCH /admin/account/{id}/suspend` | Admin | Suspender una cuenta activa |

## Reglas

- **Todo o nada:** la cuenta y el perfil se guardan en la misma transacción. Es la única excepción a los eventos asíncronos ([por qué](../domain-events.md#userregisteredevent-y-promoterregisteredevent)).
- **La imagen se sube antes** de abrir la transacción y se borra si esta falla.
- **Contraseña:** entre 10 y 72 caracteres, y nada fácil de adivinar.
- **Sesión:** access token de 15 minutos y refresh token de 30 días en una cookie `HttpOnly`. Cada refresh token vale una vez; si reaparece uno gastado, se cierra esa sesión entera ([`security.md`](../security.md)).
- **Suspender** una cuenta retira también sus refresh tokens.
- **Al entrar** se responde lo mismo si la cuenta no existe que si la contraseña está mal.

## Casos de error

| Código | Estado | Cuándo |
|---|---|---|
| `ACCOUNT_ALREADY_EXISTS` | 409 | El email ya tiene cuenta |
| `PASSWORD_TOO_SHORT`, `PASSWORD_TOO_LONG`, `PASSWORD_TOO_COMMON` | 400 | La contraseña no cumple la política |
| `INVALID_CREDENTIALS` | 401 | Email o contraseña incorrectos |
| `ACCOUNT_PENDING_APPROVAL`, `ACCOUNT_SUSPENDED` | 403 | La cuenta está pendiente o suspendida |
| `INVALID_REFRESH_TOKEN` | 401 | La sesión ha caducado, se ha cerrado o el token ya se usó |
| `PROMOTER_ALREADY_ACTIVE` | 409 | Se aprueba una cuenta que ya está activa |
| `ACCOUNT_ALREADY_SUSPENDED` | 409 | Se suspende una cuenta que no está activa |
| `ACCOUNT_NOT_FOUND` | 404 | La cuenta no existe |

## Limitaciones conocidas

- No hay recuperación de contraseña, verificación del email ni baja de cuenta.
- El registro no avisa a los administradores: ven las cuentas pendientes en su panel.
