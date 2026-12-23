package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidRatingCriterionException;

/** Algo que se valora del 1 al 5, con el nombre que quiera cada persona («luces», «ambiente»...). */
public record RatingCriterion(String label, int value) {

    private static final int MAX_LABEL_LENGTH = 60;

    public RatingCriterion {
        if (label == null || label.isBlank()) throw new InvalidRatingCriterionException("Ponle nombre al criterio.");
        if (label.length() > MAX_LABEL_LENGTH) {
            throw new InvalidRatingCriterionException("El nombre del criterio no puede superar " + MAX_LABEL_LENGTH + " caracteres.");
        }
        if (value < 1 || value > 5) throw new InvalidRatingCriterionException("La nota del criterio va de 1 a 5.");
        label = label.strip();
    }
}
