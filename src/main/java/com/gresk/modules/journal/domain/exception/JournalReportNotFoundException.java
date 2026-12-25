package com.gresk.modules.journal.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** La entrada no tiene reportes sin revisar. */
public class JournalReportNotFoundException extends NotFoundException {

    public JournalReportNotFoundException() {
        super("JOURNAL_REPORT_NOT_FOUND", "Esta entrada ya no tiene reportes pendientes.");
    }
}
