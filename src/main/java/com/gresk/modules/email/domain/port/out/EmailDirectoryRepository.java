package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.api.EmailSummaryView;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.UUID;

/** Lee lo justo de cada correo para listarlo, sin su contenido. El más reciente, primero. */
public interface EmailDirectoryRepository {

    /** @param eventId {@code null} si la producción no tiene ficha de venta */
    List<EmailSummaryView> findByShow(UUID showId, UUID eventId, PromoterId promoterId, int limit);

    List<EmailSummaryView> findUnassigned(PromoterId promoterId, int limit);

    int countUnassigned(PromoterId promoterId);

    List<EmailSummaryView> search(PromoterId promoterId, String text, int limit);
}
