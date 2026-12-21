package com.gresk.modules.overview.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class EmailNotFoundException extends NotFoundException {

    public EmailNotFoundException(UUID id) {
        super("EMAIL_MESSAGE_NOT_FOUND", "Email message not found: " + id);
    }
}
