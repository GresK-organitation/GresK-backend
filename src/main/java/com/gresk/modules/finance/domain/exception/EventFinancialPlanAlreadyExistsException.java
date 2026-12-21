package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class EventFinancialPlanAlreadyExistsException extends ConflictException {
    public EventFinancialPlanAlreadyExistsException(String linkedEventId) {
        super("FINANCIAL_PLAN_ALREADY_EXISTS", "A financial plan already exists for event: " + linkedEventId);
    }
}
