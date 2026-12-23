package com.gresk.modules.artist.application.port.in.documents;

import com.gresk.modules.artist.domain.model.documents.DocumentExpiryAlert;

import java.util.List;

public interface ListDocumentExpiryAlertsUseCase {
    List<DocumentExpiryAlert> execute(String promoterId);
}
