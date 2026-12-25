package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;

import java.util.UUID;

/** El rider que ve quien abre el enlace, sin cuenta. Cuenta la visita. */
public interface GetPublicRiderUseCase {

    /** Si el token no es el suyo o ha caducado, como si el rider no existiera. */
    Rider execute(UUID riderId, String token);
}
