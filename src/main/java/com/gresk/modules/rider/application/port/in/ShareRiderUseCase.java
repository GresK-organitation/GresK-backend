package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.shared.domain.share.ShareLink;
import com.gresk.shared.domain.share.ShareLinks;

import java.util.UUID;

/** El enlace público de un rider. */
public interface ShareRiderUseCase {

    /** Sin token si no se ha compartido. */
    ShareLink find(UUID riderId, UUID promoterId);

    /**
     * Crea el enlace, o le cambia la validez si ya funciona.
     *
     * @param days como en {@link ShareLinks#open}
     */
    Rider open(UUID riderId, UUID promoterId, Integer days);

    void revoke(UUID riderId, UUID promoterId);
}
