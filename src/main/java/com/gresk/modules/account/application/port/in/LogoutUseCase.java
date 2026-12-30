package com.gresk.modules.account.application.port.in;

import java.util.UUID;

public interface LogoutUseCase {

    /** Cierra la sesión de este dispositivo. No falla si el token no existe o ya estaba cerrado. */
    void logout(String refreshToken);

    /** Cierra la sesión de la cuenta en todos los dispositivos. */
    void logoutAll(UUID accountId);
}
