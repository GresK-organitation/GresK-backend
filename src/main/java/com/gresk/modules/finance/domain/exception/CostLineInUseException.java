package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.UUID;

public class CostLineInUseException extends ConflictException {
    public CostLineInUseException(UUID costLineId) {
        super("COST_LINE_IN_USE", "Cost line has supplier invoices: " + costLineId);
    }
}
