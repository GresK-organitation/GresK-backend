package com.gresk.modules.expense.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato del gasto no es válido. El mensaje es para la promotora. */
public class InvalidExpenseException extends ValidationException {
    public InvalidExpenseException(String message) { super("INVALID_EXPENSE", message); }
}
