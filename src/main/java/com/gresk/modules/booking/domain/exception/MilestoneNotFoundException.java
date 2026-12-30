package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** La reserva no tiene ese hito. */
public class MilestoneNotFoundException extends NotFoundException {

    public MilestoneNotFoundException(UUID milestoneId) {
        super("MILESTONE_NOT_FOUND", "La reserva no tiene el hito " + milestoneId);
    }
}
