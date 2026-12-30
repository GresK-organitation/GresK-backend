package com.gresk.modules.email.domain.exception;

import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.shared.domain.exception.NotFoundException;

public class EmailMessageNotFoundException extends NotFoundException {
    public EmailMessageNotFoundException(EmailMessageId id) {
        super("EMAIL_MESSAGE_NOT_FOUND", "Email message not found: " + id);
    }
}
