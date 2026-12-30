package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** El código es anterior a que también se reactivaran cuentas de fans; se mantiene para no romper a quien lo lea. */
public class AccountAlreadyActiveException extends ConflictException {
    public AccountAlreadyActiveException() {
        super("PROMOTER_ALREADY_ACTIVE", "The account is already active");
    }
}
