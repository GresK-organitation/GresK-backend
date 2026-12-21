package com.gresk.modules.email.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.modules.email.domain.model.EmailDraftReplyId;

public class DraftReplyNotFoundException extends NotFoundException {
    public DraftReplyNotFoundException(EmailDraftReplyId id) {
        super("DRAFT_REPLY_NOT_FOUND", "Draft reply not found: " + id);
    }
}
