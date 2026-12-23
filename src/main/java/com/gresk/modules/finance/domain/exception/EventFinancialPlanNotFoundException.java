package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class EventFinancialPlanNotFoundException extends NotFoundException {
    public EventFinancialPlanNotFoundException(UUID id) {
        super("FINANCIAL_PLAN_NOT_FOUND", "Financial plan not found: " + id);
    }
}
