package com.gresk.modules.email.domain.exception;

import com.gresk.modules.email.domain.model.EmailDraftReplyId;
import com.gresk.shared.domain.exception.NotFoundException;

public class DraftReplyNotFoundException extends NotFoundException {
    public DraftReplyNotFoundException(EmailDraftReplyId id) {
        super("DRAFT_REPLY_NOT_FOUND", "Draft reply not found: " + id);
    }
}
