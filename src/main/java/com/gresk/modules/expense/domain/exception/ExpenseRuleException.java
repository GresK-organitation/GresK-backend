package com.gresk.modules.expense.domain.exception;

/** La operación no se puede hacer en el estado actual del gasto o de la producción. El mensaje es para la promotora. */
public class ExpenseRuleException extends RuntimeException {
    public ExpenseRuleException(String message) { super(message); }
}
