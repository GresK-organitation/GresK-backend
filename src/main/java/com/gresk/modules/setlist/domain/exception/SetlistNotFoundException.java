package com.gresk.modules.setlist.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class SetlistNotFoundException extends NotFoundException {
    public SetlistNotFoundException(String message) {
        super("SETLIST_NOT_FOUND", message);
    }
}
