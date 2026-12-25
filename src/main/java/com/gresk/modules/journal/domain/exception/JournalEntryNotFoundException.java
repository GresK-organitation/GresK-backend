package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La entrada no existe, o quien la pide no la puede ver o no es suya. */
public class JournalEntryNotFoundException extends NotFoundException {

    public JournalEntryNotFoundException() {
        super("JOURNAL_ENTRY_NOT_FOUND", "No encontramos esta entrada del diario.");
    }
}
