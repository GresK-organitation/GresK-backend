package com.gresk.modules.email.domain.model.valueobject;

import com.gresk.modules.email.domain.model.EmailAttachment;

/** Un adjunto de una producción y el correo en el que llegó. */
public record ShowDocument(EmailAttachment attachment, String emailSubject, String sender) {}
