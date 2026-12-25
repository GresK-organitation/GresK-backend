package com.gresk.modules.email.domain.port.out;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.EmailAttachmentId;
import com.gresk.modules.email.domain.model.EmailMessageId;
import com.gresk.modules.email.domain.model.valueobject.ShowDocument;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.PromoterId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailAttachmentRepository {

    EmailAttachment save(EmailAttachment attachment);

    Optional<EmailAttachment> findById(EmailAttachmentId id);

    List<EmailAttachment> findByEmail(EmailMessageId emailId);

    /** ¿Está ya en el correo, por su sitio o por su contenido? Lo que se envía desde GresK vuelve después al sincronizar. */
    boolean exists(EmailMessageId emailId, String partId, String sha256);

    /** El nombre de uno que llegó en un correo de esa producción y no está bloqueado. */
    Optional<String> findNameInShow(EmailAttachmentId id, UUID showId, PromoterId promoterId);

    /** Los de los correos de una producción, el más reciente primero. */
    PageResult<ShowDocument> findPageByShow(UUID showId, PromoterId promoterId, PageQuery page);
}
