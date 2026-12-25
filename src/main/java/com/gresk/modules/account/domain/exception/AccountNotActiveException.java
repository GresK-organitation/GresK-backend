package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** Solo se suspende una cuenta activa. */
public class AccountNotActiveException extends ConflictException {
    public AccountNotActiveException() {
        super("ACCOUNT_ALREADY_SUSPENDED", "Only an active account can be suspended");
    }
}
