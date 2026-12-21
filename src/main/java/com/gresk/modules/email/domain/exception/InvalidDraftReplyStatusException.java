package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class InvalidDraftReplyStatusException extends ConflictException {
    public InvalidDraftReplyStatusException(String message) {
        super("INVALID_DRAFT_REPLY_STATUS", message);
    }
}
