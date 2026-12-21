package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ForbiddenLogisticsOperationException extends ForbiddenException {
    public ForbiddenLogisticsOperationException(String message) {
        super("LOGISTICS_FORBIDDEN", message);
    }
}
