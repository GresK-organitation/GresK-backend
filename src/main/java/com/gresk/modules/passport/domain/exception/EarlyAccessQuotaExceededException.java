package com.gresk.modules.passport.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class EarlyAccessQuotaExceededException extends BusinessRuleException {
    public EarlyAccessQuotaExceededException(String message) { super("EARLY_ACCESS_QUOTA_EXCEEDED", message); }
}
