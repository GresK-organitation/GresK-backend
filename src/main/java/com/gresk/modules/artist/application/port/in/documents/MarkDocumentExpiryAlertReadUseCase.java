package com.gresk.modules.artist.application.port.in.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;

public interface MarkDocumentExpiryAlertReadUseCase {
    DocumentExpiryAlert execute(String alertId, String promoterId);
}
