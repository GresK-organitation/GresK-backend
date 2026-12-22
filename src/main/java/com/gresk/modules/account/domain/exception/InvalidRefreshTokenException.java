package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.UnauthorizedException;

/** La sesión no existe, ha caducado, se ha cerrado o su token ya se había usado. No se dice cuál. */
public class InvalidRefreshTokenException extends UnauthorizedException {

    public InvalidRefreshTokenException() {
        super("INVALID_REFRESH_TOKEN", "The session is no longer valid");
    }
}
