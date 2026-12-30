package com.gresk.modules.account.application.port.in;

import com.gresk.modules.account.application.dto.Session;

public interface RefreshSessionUseCase {

    /**
     * Cambia un refresh token por una sesión renovada. El token usado deja de valer.
     *
     * @throws com.gresk.modules.account.domain.exception.InvalidRefreshTokenException si no vale; si además ya se
     *         había usado, se cierra toda su familia
     */
    Session execute(String refreshToken, String userAgent);
}
