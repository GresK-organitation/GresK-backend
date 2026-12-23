package com.gresk.modules.artist.domain.exception.documents;

import com.gresk.shared.domain.exception.NotFoundException;

public class DocumentExpiryAlertNotFoundException extends NotFoundException {
    public DocumentExpiryAlertNotFoundException(String alertId) {
        super("DOCUMENT_EXPIRY_ALERT_NOT_FOUND", "Document expiry alert not found: " + alertId);
    }
}
