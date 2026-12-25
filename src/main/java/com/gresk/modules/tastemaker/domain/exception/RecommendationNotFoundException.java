package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La recomendación no existe, o quien la pide no la puede ver o no es suya. */
public class RecommendationNotFoundException extends NotFoundException {

    public RecommendationNotFoundException() {
        super("RECOMMENDATION_NOT_FOUND", "No encontramos esta recomendación.");
    }
}
