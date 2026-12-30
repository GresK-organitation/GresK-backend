package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailAttachment;

import java.util.List;
import java.util.UUID;

/** Los ficheros de un correo, también los bloqueados por seguridad, con el motivo. */
public interface ListEmailAttachmentsUseCase {

    List<EmailAttachment> execute(UUID emailId, UUID promoterId);
}
