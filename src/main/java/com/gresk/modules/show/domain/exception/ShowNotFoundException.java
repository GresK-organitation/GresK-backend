package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ShowNotFoundException extends NotFoundException {
    public ShowNotFoundException(String id) {
        super("SHOW_NOT_FOUND", "Show not found: " + id);
    }
}
