package com.gresk.modules.artist.domain.exception.documents;

import com.gresk.shared.domain.exception.ForbiddenException;

public class DocumentExpiryAlertNotOwnedException extends ForbiddenException {
    public DocumentExpiryAlertNotOwnedException() {
        super("DOCUMENT_EXPIRY_ALERT_NOT_OWNED", "Document expiry alert does not belong to this promoter");
    }
}
