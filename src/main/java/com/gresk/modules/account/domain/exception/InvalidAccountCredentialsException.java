package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.UnauthorizedException;

public class InvalidAccountCredentialsException extends UnauthorizedException {

    public InvalidAccountCredentialsException() {
        super("INVALID_CREDENTIALS", "Invalid credentials");
    }
}
