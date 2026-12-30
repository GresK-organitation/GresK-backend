package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** El elemento ya estaba en la lista. */
public class DuplicateListItemException extends ConflictException {

    public DuplicateListItemException() {
        super("DUPLICATE_LIST_ITEM", "Ese elemento ya está en la lista.");
    }
}
