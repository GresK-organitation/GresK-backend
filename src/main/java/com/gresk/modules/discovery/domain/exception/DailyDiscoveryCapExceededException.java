package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;
import com.gresk.modules.user.domain.model.UserId;

/** Se ha superado el máximo de descubrimientos nuevos que un usuario puede registrar por día. */
public class DailyDiscoveryCapExceededException extends DomainException {

    public DailyDiscoveryCapExceededException(UserId userId, int cap) {
        super(ErrorCategory.RATE_LIMITED, "DAILY_DISCOVERY_CAP_EXCEEDED", "User " + userId.value() + " has exceeded the daily discovery cap of " + cap);
    }
}
