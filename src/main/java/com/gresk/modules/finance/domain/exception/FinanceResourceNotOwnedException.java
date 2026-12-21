package com.gresk.modules.finance.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

/** Excepción genérica de propiedad para los agregados del módulo finance (evita duplicar la misma excepción por agregado). */
public class FinanceResourceNotOwnedException extends ForbiddenException {
    public FinanceResourceNotOwnedException() {
        super("FINANCE_FORBIDDEN", "You do not have permission to access this financial resource");
    }
}
