package com.gresk.shared.domain.exception;

/** Los datos son correctos, pero una regla de negocio impide la operación (422). */
public class BusinessRuleException extends DomainException {

    public BusinessRuleException(String code, String message, Object... args) {
        super(ErrorCategory.BUSINESS_RULE, code, message, args);
    }
}
