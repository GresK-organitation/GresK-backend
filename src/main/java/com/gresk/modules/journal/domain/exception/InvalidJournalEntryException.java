package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

/** El contenido de la entrada no cumple alguna regla; el mensaje dice cuál. */
public class InvalidJournalEntryException extends BusinessRuleException {

    public InvalidJournalEntryException(String message) {
        super("INVALID_JOURNAL_ENTRY", message);
    }
}
