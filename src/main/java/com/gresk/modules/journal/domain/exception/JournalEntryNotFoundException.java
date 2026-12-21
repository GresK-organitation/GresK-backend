package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class JournalEntryNotFoundException extends NotFoundException {
    public JournalEntryNotFoundException(String message) {
        super("JOURNAL_ENTRY_NOT_FOUND", message);
    }
}
