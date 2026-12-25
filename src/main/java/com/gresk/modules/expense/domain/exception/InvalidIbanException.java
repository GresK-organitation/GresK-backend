package com.gresk.modules.expense.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

public class InvalidIbanException extends ValidationException {
    public InvalidIbanException() { super("INVALID_IBAN", "El IBAN no es correcto. Revisa que no falte ni sobre ningún número."); }
}
