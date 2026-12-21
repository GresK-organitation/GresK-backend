package com.gresk.modules.user.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class EmailAlreadyExistsException extends ConflictException {
    public EmailAlreadyExistsException(String email) {
        super("EMAIL_ALREADY_EXISTS", "Email already exists: " + email);
    }
}
