package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El título, la descripción, el tamaño o el orden de la lista no valen. */
public class InvalidCuratedListException extends BusinessRuleException {

    public InvalidCuratedListException(String message) {
        super("INVALID_CURATED_LIST", message);
    }
}
