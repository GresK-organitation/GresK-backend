package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;

import java.util.UUID;

public interface GetRiderUseCase {

    Rider execute(UUID riderId, UUID promoterId);
}
