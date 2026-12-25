package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class AccountNotFoundException extends NotFoundException {
    public AccountNotFoundException(UUID accountId) {
        super("ACCOUNT_NOT_FOUND", "Account not found: " + accountId);
    }
}
