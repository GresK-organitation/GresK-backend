package com.gresk.modules.journal.domain.port.out;

import com.gresk.modules.journal.domain.model.JournalReportStatus;
import com.gresk.modules.journal.domain.model.PendingJournalReport;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.JournalEntryId;
import com.gresk.shared.domain.id.UserId;

/** Reportes de entradas públicas. */
public interface JournalReportRepository {

    /** Reportar dos veces la misma entrada no crea un segundo reporte. */
    void report(JournalEntryId entryId, UserId reporterId);

    /** Si un administrador la ha retirado. */
    boolean isRemoved(JournalEntryId entryId);

    /** Entradas con reportes sin revisar; la que lleva más tiempo esperando, primero. */
    PageResult<PendingJournalReport> findPending(PageQuery page);

    /** Cierra los reportes sin revisar de una entrada; devuelve cuántos había. */
    int resolvePending(JournalEntryId entryId, JournalReportStatus status, UserId adminId);
}
