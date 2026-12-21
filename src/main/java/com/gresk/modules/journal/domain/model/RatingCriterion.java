package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidRatingCriterionException;

/**
 * A user-defined valuation criterion (e.g. "luces", "interacción con el público"),
 * freeform per entry — not backed by a fixed catalog of criteria.
 */
public record RatingCriterion(String label, int value) {

    private static final int MAX_LABEL_LENGTH = 60;

    public RatingCriterion {
        if (label == null || label.isBlank()) {
            throw new InvalidRatingCriterionException("Ponle nombre al criterio");
        }
        if (label.length() > MAX_LABEL_LENGTH) {
            throw new InvalidRatingCriterionException(
                    "El nombre del criterio no puede superar " + MAX_LABEL_LENGTH + " caracteres");
        }
        if (value < 1 || value > 5) {
            throw new InvalidRatingCriterionException(
                    "La nota del criterio va de 1 a 5");
        }
        label = label.strip();
    }

    public static RatingCriterion of(String label, int value) {
        return new RatingCriterion(label, value);
    }
}
