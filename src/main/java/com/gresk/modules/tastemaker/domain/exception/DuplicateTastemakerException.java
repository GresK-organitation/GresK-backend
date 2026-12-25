package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** La cuenta ya tiene un perfil de creador. */
public class DuplicateTastemakerException extends ConflictException {

    public DuplicateTastemakerException() {
        super("DUPLICATE_TASTEMAKER", "Esta cuenta ya tiene un perfil de creador.");
    }
}
