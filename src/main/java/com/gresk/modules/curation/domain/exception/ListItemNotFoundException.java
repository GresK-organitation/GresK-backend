package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** El elemento no está en la lista. */
public class ListItemNotFoundException extends NotFoundException {

    public ListItemNotFoundException() {
        super("LIST_ITEM_NOT_FOUND", "No encontramos este elemento en la lista.");
    }
}
