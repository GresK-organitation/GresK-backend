package com.gresk.modules.email.domain.exception;

import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.shared.domain.exception.NotFoundException;

public class EmailAttachmentNotFoundException extends NotFoundException {
    public EmailAttachmentNotFoundException(EmailAttachmentId id) {
        super("EMAIL_ATTACHMENT_NOT_FOUND", "Email attachment not found: " + id);
    }
}
