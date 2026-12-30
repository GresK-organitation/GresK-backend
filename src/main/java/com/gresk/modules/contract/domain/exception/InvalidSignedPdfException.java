package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El fichero no sirve como contrato firmado. El mensaje es para el usuario. */
public class InvalidSignedPdfException extends BusinessRuleException {

    public InvalidSignedPdfException(String message) {
        super("INVALID_SIGNED_PDF", message);
    }
}
