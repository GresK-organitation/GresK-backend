package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailAttachment;
import com.gresk.modules.email.domain.model.valueobject.AttachmentKind;

import java.util.UUID;

/** La promotora da por bueno un fichero, que pasa a ser un documento de la producción, o lo rechaza. */
public interface ReviewEmailAttachmentUseCase {

    /** El correo tiene que estar en una producción. {@code correctedKind} es null si el tipo propuesto es el bueno. */
    EmailAttachment accept(UUID attachmentId, UUID promoterId, AttachmentKind correctedKind);

    EmailAttachment reject(UUID attachmentId, UUID promoterId);
}
