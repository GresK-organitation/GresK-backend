package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.UUID;

public class EventFinancialPlanAlreadyExistsException extends ConflictException {
    public EventFinancialPlanAlreadyExistsException(UUID eventId) {
        super("FINANCIAL_PLAN_ALREADY_EXISTS", "A financial plan already exists for event: " + eventId);
    }
}
