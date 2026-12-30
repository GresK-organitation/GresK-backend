package com.gresk.modules.expense.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Los datos con los que se quiere cerrar una producción no son válidos. */
public class InvalidClosingException extends ValidationException {
    public InvalidClosingException(String message) { super("INVALID_CLOSING", message); }
}
