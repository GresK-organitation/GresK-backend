package com.gresk.modules.journal.application.port.in;

import java.util.UUID;

/** Un administrador cierra los reportes de una entrada. */
public interface ResolveJournalReportsUseCase {

    /** La entrada deja de verse para todos menos para su autor. */
    void remove(UUID entryId, UUID adminId);

    /** La entrada se sigue viendo, salvo en las listas de quien la reportó. */
    void dismiss(UUID entryId, UUID adminId);
}
