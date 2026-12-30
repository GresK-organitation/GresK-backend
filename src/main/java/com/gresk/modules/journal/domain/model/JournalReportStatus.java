package com.gresk.modules.journal.domain.model;

public enum JournalReportStatus {
    PENDING,
    /** Un administrador retiró la entrada: solo la ve su autor. */
    REMOVED,
    DISMISSED
}
