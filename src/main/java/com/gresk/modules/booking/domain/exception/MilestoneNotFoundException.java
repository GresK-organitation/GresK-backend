package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class MilestoneNotFoundException extends NotFoundException {
    public MilestoneNotFoundException(String milestoneId) {
        super("MILESTONE_NOT_FOUND", "Milestone not found: " + milestoneId);
    }
}
