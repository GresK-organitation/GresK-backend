package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class EventFinancialPlanNotFoundException extends NotFoundException {
    public EventFinancialPlanNotFoundException(String id) {
        super("FINANCIAL_PLAN_NOT_FOUND", "Event financial plan not found: " + id);
    }
}
