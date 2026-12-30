package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.RiderLineItem;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;

import java.util.UUID;

public interface AddLineItemUseCase {

    RiderLineItem execute(UUID riderId, UUID promoterId, LineItemRequest item);
}
