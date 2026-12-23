package com.gresk.modules.rider.application.port.in;

import java.util.UUID;

public interface RemoveLineItemUseCase {

    void execute(UUID riderId, UUID promoterId, UUID itemId);
}
