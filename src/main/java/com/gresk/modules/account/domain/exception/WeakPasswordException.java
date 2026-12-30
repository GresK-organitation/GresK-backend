package com.gresk.modules.account.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** La contraseña elegida al registrarse no cumple la política. */
public class WeakPasswordException extends ValidationException {

    private WeakPasswordException(String code, String message, Object... args) {
        super(code, message, args);
    }

    public static WeakPasswordException tooShort(int min) {
        return new WeakPasswordException("PASSWORD_TOO_SHORT", "The password is too short", min);
    }

    public static WeakPasswordException tooLong() {
        return new WeakPasswordException("PASSWORD_TOO_LONG", "The password is too long");
    }

    public static WeakPasswordException tooCommon() {
        return new WeakPasswordException("PASSWORD_TOO_COMMON", "The password is too common");
    }
}
