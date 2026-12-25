package com.gresk.modules.expense.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ExpenseNotFoundException extends NotFoundException {
    public ExpenseNotFoundException(String message) { super("EXPENSE_NOT_FOUND", message); }
}
