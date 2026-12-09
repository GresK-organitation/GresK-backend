package com.gresk.modules.email.application.dto;

import com.gresk.modules.email.domain.model.EmailAttachment;

/** Adjunto junto con el email del que viene, para listarlo en la ficha de la producción. */
public record ShowDocument(EmailAttachment attachment, String emailSubject, String sender) {}
