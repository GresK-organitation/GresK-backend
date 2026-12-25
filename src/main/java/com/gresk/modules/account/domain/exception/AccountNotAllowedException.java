package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** La contraseña es correcta, pero la cuenta no puede entrar. Solo se lanza después de comprobarla. */
public class AccountNotAllowedException extends ForbiddenException {

    private AccountNotAllowedException(String code, String message) {
        super(code, message);
    }

    public static AccountNotAllowedException pendingApproval() {
        return new AccountNotAllowedException("ACCOUNT_PENDING_APPROVAL", "The account is waiting for approval");
    }

    public static AccountNotAllowedException suspended() {
        return new AccountNotAllowedException("ACCOUNT_SUSPENDED", "The account is suspended");
    }
}
