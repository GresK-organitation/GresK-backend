package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Claude ha contestado, pero no con lo que se le pidió. La respuesta se ha pagado igual. */
public class AiBadResponseException extends DomainException {

    private final long tokens;

    public AiBadResponseException(long tokens) {
        super(ErrorCategory.EXTERNAL_SERVICE, "AI_BAD_RESPONSE", "La respuesta de la IA no tiene el formato pedido");
        this.tokens = tokens;
    }

    public long tokens() {
        return tokens;
    }
}
