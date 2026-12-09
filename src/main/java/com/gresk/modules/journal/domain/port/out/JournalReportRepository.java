package com.gresk.modules.journal.domain.port.out;

import com.gresk.modules.journal.domain.model.JournalEntryId;
import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.model.PendingJournalReport;
import com.gresk.modules.user.domain.model.UserId;

import java.util.List;

public interface JournalReportRepository {
    /** Idempotente: reportar dos veces la misma entrada no crea un segundo reporte. */
    void report(JournalEntryId entryId, UserId reporterId);
    boolean isRemoved(JournalEntryId entryId);
    List<PendingJournalReport> findPending();
    /** Cierra los reportes pendientes de la entrada; devuelve cuántos cerró. */
    int resolvePending(JournalEntryId entryId, JournalReportStatus status, UserId adminId);
}
