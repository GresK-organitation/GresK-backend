package com.gresk.modules.expense.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** La operación no se puede hacer en el estado actual del gasto o de la producción. El mensaje es para la promotora. */
public class ExpenseRuleException extends BusinessRuleException {
    public ExpenseRuleException(String message) { super("EXPENSE_RULE", message); }
}
