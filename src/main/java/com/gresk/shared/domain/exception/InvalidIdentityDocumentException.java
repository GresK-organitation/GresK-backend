package com.gresk.shared.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidIdentityDocumentException extends ValidationException {
    public InvalidIdentityDocumentException(String message) {
        super("INVALID_IDENTITY_DOCUMENT", message);
    }
}
