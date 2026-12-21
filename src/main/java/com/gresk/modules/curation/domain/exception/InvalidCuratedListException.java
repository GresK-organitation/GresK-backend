package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidCuratedListException extends BusinessRuleException {
    public InvalidCuratedListException(String message) {
        super("INVALID_CURATED_LIST", message);
    }
}
