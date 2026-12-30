package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.UUID;

public class SettlementAgreementAlreadyActiveException extends ConflictException {
    public SettlementAgreementAlreadyActiveException(UUID contractId) {
        super("SETTLEMENT_AGREEMENT_ALREADY_ACTIVE", "Ese contrato ya tiene una liquidación. Ábrela en Liquidaciones para corregirla.");
    }
}
