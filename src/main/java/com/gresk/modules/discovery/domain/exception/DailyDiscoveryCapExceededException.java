package com.gresk.modules.discovery.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Esa persona ya ha apuntado hoy todos los artistas nuevos que se permiten. */
public class DailyDiscoveryCapExceededException extends DomainException {

    public DailyDiscoveryCapExceededException(int cap) {
        super(ErrorCategory.RATE_LIMITED, "DAILY_DISCOVERY_CAP_EXCEEDED", "Se ha llegado al máximo de " + cap + " descubrimientos al día");
    }
}
