package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** No quedan plazas de acceso anticipado. */
public class EarlyAccessQuotaExceededException extends BusinessRuleException {

    public EarlyAccessQuotaExceededException() {
        super("EARLY_ACCESS_QUOTA_EXCEEDED", "El cupo de acceso anticipado se ha agotado.");
    }
}
