package com.gresk.modules.trends.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un periodo que acaba antes de empezar, o que dura menos de cinco minutos. */
public class InvalidPeriodException extends ValidationException {

    public InvalidPeriodException() {
        super("INVALID_PERIOD", "The period must end after it starts");
    }
}
