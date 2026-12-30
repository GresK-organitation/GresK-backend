package com.gresk.modules.email.domain.model.valueobject;

import java.time.Instant;
import java.util.List;

/**
 * Un mensaje leído de Gmail.
 *
 * @param sentByPromoter lo escribió ella, desde Gmail o desde GresK
 */
public record IncomingEmail(String messageId, String threadId, EmailContent content, Instant receivedAt, boolean sentByPromoter,
                            List<AttachmentRef> attachments) {

    /** Un fichero sin descargar. {@code partId} no cambia entre lecturas; {@code attachmentId} sí puede. */
    public record AttachmentRef(String partId, String attachmentId, String filename, String mimeType) {}
}
