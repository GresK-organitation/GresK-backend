package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class PrivateAccountException extends ForbiddenException {
    public PrivateAccountException(String message) { super("PRIVATE_ACCOUNT", message); }
}
