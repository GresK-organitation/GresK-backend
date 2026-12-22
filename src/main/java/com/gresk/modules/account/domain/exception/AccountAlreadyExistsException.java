package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class AccountAlreadyExistsException extends ConflictException {

    public AccountAlreadyExistsException() {
        super("ACCOUNT_ALREADY_EXISTS", "An account with this email already exists");
    }
}
