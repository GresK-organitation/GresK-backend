package com.gresk.modules.discovery.domain.exception;

import com.gresk.modules.user.domain.model.UserId;

/** Se ha superado el máximo de descubrimientos nuevos que un usuario puede registrar por día. */
public class DailyDiscoveryCapExceededException extends RuntimeException {

    public DailyDiscoveryCapExceededException(UserId userId, int cap) {
        super("User " + userId.value() + " has exceeded the daily discovery cap of " + cap);
    }
}
