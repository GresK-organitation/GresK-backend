package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ListItemNotFoundException extends NotFoundException {
    public ListItemNotFoundException(String message) {
        super("LIST_ITEM_NOT_FOUND", message);
    }
}
