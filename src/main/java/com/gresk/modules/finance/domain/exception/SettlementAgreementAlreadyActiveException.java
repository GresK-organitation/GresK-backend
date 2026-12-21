package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class SettlementAgreementAlreadyActiveException extends ConflictException {
    public SettlementAgreementAlreadyActiveException(String linkedContractId) {
        super("SETTLEMENT_AGREEMENT_ALREADY_ACTIVE", "An active settlement agreement already exists for contract: " + linkedContractId);
    }
}
