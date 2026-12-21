package com.gresk.modules.expense.domain.exception;

public class ExpenseNotFoundException extends RuntimeException {
    public ExpenseNotFoundException(String message) { super(message); }
}
