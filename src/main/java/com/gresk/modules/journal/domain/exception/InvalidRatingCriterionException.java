package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidRatingCriterionException extends BusinessRuleException {

    public InvalidRatingCriterionException(String message) {
        super("INVALID_RATING_CRITERION", message);
    }
}
