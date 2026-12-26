package com.gresk.modules.email.infrastructure.web.dto;

import com.gresk.modules.email.domain.model.valueobject.MailLabel;

public record GmailLabelResponse(String id, String name) {

    public static GmailLabelResponse from(MailLabel label) {
        return label == null ? null : new GmailLabelResponse(label.id(), label.name());
    }
}
