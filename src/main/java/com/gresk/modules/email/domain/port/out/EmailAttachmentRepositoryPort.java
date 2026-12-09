package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailAttachmentRepositoryPort {
    EmailAttachment           save(EmailAttachment attachment);
    Optional<EmailAttachment> findById(EmailAttachmentId id);
    List<EmailAttachment>     findByEmailId(EmailMessageId emailId);
    boolean                   existsByEmailIdAndPartId(EmailMessageId emailId, String partId);

    /** ¿Ya hay en este email un adjunto con el mismo contenido? (evita duplicar el que se envió y luego se sincroniza) */
    boolean                   existsByEmailIdAndSha256(EmailMessageId emailId, String sha256);

    /** Adjuntos de los emails vinculados a una producción de la promotora, el más reciente primero. */
    List<EmailAttachment>     findByShowId(UUID showId, PromoterId promoterId);
}
