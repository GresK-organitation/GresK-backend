package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.domain.model.Rider;

import java.util.UUID;

/** Indica quién pone un ítem. */
public interface SetLineItemFulfillmentUseCase {

    Rider execute(UUID riderId, UUID promoterId, UUID itemId, FulfillmentSource source);
}
