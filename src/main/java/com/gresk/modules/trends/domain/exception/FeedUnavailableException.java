package com.gresk.modules.trends.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** No se ha podido leer un feed: no responde, su dirección no se permite o lo que devuelve no es un feed. */
public class FeedUnavailableException extends DomainException {

    public FeedUnavailableException(String message, Throwable cause) {
        super(ErrorCategory.EXTERNAL_SERVICE, "FEED_UNAVAILABLE", message, cause);
    }
}
