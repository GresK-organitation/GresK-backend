package com.gresk.modules.logistics.application.port.in;

import com.gresk.modules.logistics.domain.model.Tour;

import java.util.UUID;

public interface GetTourUseCase {

    Tour execute(UUID tourId, UUID promoterId);
}
