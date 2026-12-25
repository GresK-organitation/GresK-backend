package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** La promotora ha gastado los tokens de hoy. Se renuevan a medianoche. */
public class AiLimitReachedException extends DomainException {

    public AiLimitReachedException() {
        super(ErrorCategory.RATE_LIMITED, "AI_LIMIT_REACHED", "Se ha alcanzado el límite diario de uso de la IA");
    }
}
