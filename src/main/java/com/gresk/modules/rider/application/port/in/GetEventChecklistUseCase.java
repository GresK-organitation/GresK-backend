package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.application.dto.ChecklistReview;

import java.util.UUID;

public interface GetEventChecklistUseCase {

    ChecklistReview execute(UUID eventId, UUID promoterId);
}
