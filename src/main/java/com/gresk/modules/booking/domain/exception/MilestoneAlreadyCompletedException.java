package com.gresk.modules.booking.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class MilestoneAlreadyCompletedException extends BusinessRuleException {
    public MilestoneAlreadyCompletedException(String milestoneId) {
        super("MILESTONE_ALREADY_COMPLETED", "Milestone already completed: " + milestoneId);
    }
}
