package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class SettlementNotFoundException extends NotFoundException {
    public SettlementNotFoundException(UUID id) {
        super("SETTLEMENT_NOT_FOUND", "Settlement not found: " + id);
    }
}
