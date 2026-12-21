package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class SettlementNotFoundException extends NotFoundException {
    public SettlementNotFoundException(String id) {
        super("SETTLEMENT_NOT_FOUND", "Settlement not found: " + id);
    }
}
