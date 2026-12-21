package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class SettlementAgreementNotFoundException extends NotFoundException {
    public SettlementAgreementNotFoundException(String id) {
        super("SETTLEMENT_AGREEMENT_NOT_FOUND", "Settlement agreement not found: " + id);
    }
}
