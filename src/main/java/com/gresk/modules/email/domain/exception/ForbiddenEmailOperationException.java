package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ForbiddenEmailOperationException extends ForbiddenException {
    public ForbiddenEmailOperationException(String message) {
        super("EMAIL_FORBIDDEN", message);
    }
}
