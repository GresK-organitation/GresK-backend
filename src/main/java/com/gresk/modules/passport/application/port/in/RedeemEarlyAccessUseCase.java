package com.gresk.modules.passport.application.port.in;

import java.util.UUID;

/** Un fan canjea el acceso anticipado de un evento, una sola vez. */
public interface RedeemEarlyAccessUseCase {

    void execute(UUID userId, UUID eventId);
}
