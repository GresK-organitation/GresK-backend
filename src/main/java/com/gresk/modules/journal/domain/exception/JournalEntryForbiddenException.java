package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class JournalEntryForbiddenException extends ForbiddenException {
    public JournalEntryForbiddenException(String message) {
        super("JOURNAL_ENTRY_FORBIDDEN", message);
    }
}
