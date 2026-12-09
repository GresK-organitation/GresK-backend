package com.gresk.modules.email.domain.exception;

import com.gresk.modules.email.domain.model.EmailAttachmentId;

public class EmailAttachmentNotFoundException extends RuntimeException {
    public EmailAttachmentNotFoundException(EmailAttachmentId id) {
        super("Email attachment not found: " + id);
    }
}
