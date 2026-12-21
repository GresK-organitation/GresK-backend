package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class AccountAlreadyExistsException extends ConflictException {

    public AccountAlreadyExistsException(String email) {
        super("ACCOUNT_ALREADY_EXISTS", "Account already exists for email: " + email);
    }
}
