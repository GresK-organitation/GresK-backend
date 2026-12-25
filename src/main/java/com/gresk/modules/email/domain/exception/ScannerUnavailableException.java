package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** El antivirus no respondió: sin veredicto, el adjunto no se guarda ni se envía. */
public class ScannerUnavailableException extends DomainException {
    public ScannerUnavailableException(String message, Throwable cause) {
        super(ErrorCategory.SERVICE_UNAVAILABLE, "MALWARE_SCANNER_UNAVAILABLE", message, cause);
    }
}
