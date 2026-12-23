package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;

import java.util.UUID;

/** Da el rider por listo: desde entonces se puede vincular a un concierto. */
public interface PublishRiderUseCase {

    Rider execute(UUID riderId, UUID promoterId);
}
