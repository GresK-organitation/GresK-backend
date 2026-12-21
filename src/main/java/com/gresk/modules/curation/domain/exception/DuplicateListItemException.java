package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class DuplicateListItemException extends ConflictException {
    public DuplicateListItemException(String message) {
        super("DUPLICATE_LIST_ITEM", message);
    }
}
