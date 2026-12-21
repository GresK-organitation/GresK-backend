package com.gresk.modules.overview.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class ShowNotFoundException extends NotFoundException {

    public ShowNotFoundException(UUID id) {
        super("SHOW_NOT_FOUND", "Show not found: " + id);
    }
}
