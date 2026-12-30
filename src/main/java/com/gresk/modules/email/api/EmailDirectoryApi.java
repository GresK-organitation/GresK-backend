package com.gresk.modules.email.api;

import java.util.List;
import java.util.UUID;

/** Los correos de una promotora, para listarlos y buscarlos desde otros módulos. El más reciente, primero. */
public interface EmailDirectoryApi {

    /**
     * Los de una producción, estén vinculados a ella o a su ficha de venta.
     *
     * @param eventId {@code null} si no tiene ficha
     */
    List<EmailSummaryView> findByShow(UUID showId, UUID eventId, UUID promoterId, int limit);

    /** Los que están pendientes de asignar a una producción o de marcar como generales. */
    List<EmailSummaryView> findUnassigned(UUID promoterId, int limit);

    int countUnassigned(UUID promoterId);

    /** Los que tienen ese texto en el asunto o en el remitente. */
    List<EmailSummaryView> search(UUID promoterId, String text, int limit);

    /** @throws com.gresk.shared.domain.exception.NotFoundException {@code EMAIL_MESSAGE_NOT_FOUND} si no existe o es de otra promotora */
    EmailTextView getText(UUID emailId, UUID promoterId);
}
