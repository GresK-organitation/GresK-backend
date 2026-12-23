package com.gresk.modules.social.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** La cuenta es privada y quien pregunta no la sigue. Es un 403 y no un 404: que la cuenta existe no es ningún secreto. */
public class PrivateAccountException extends ForbiddenException {

    public PrivateAccountException() {
        super("PRIVATE_ACCOUNT", "Esta cuenta es privada.");
    }
}
