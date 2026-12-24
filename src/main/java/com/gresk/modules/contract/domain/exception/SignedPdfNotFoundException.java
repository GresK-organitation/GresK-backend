package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.ContractId;

public class SignedPdfNotFoundException extends NotFoundException {

    public SignedPdfNotFoundException(ContractId contractId) {
        super("SIGNED_PDF_NOT_FOUND", "Contract " + contractId + " has no signed PDF");
    }
}
