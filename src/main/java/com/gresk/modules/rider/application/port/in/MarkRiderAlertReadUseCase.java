package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.domain.model.RiderAlert;

import java.util.UUID;

public interface MarkRiderAlertReadUseCase {

    RiderAlert execute(UUID alertId, UUID promoterId);
}
