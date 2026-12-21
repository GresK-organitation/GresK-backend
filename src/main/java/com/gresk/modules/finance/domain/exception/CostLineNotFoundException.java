package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class CostLineNotFoundException extends NotFoundException {
    public CostLineNotFoundException(String id) {
        super("COST_LINE_NOT_FOUND", "Cost line not found: " + id);
    }
}
