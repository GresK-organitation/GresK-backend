package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.DomainException;
import com.gresk.shared.domain.exception.ErrorCategory;

/** Claude no contesta, rechaza la petición o lleva un rato fallando y no se le llama. El mensaje nunca lleva lo que se le envió. */
public class AiUnavailableException extends DomainException {

    public AiUnavailableException(String reason) {
        super(ErrorCategory.EXTERNAL_SERVICE, "AI_UNAVAILABLE", "La IA no está disponible: " + reason);
    }
}
