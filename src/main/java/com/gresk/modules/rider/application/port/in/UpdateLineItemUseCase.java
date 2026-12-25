package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;

import java.util.UUID;

public interface UpdateLineItemUseCase {

    Rider execute(UUID riderId, UUID promoterId, UUID itemId, LineItemRequest item);
}
