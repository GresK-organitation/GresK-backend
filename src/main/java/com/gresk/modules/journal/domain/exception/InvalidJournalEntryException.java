package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidJournalEntryException extends BusinessRuleException {
    public InvalidJournalEntryException(String message) {
        super("INVALID_JOURNAL_ENTRY", message);
    }
}
