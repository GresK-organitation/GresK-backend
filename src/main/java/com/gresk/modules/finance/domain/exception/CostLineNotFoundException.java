package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class CostLineNotFoundException extends NotFoundException {
    public CostLineNotFoundException(UUID id) {
        super("COST_LINE_NOT_FOUND", "Cost line not found: " + id);
    }
}
