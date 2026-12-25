package com.gresk.modules.artist.application.port.in.documents;

import com.gresk.modules.artist.application.dto.documents.DocumentExpiryAlertDetails;

import java.util.UUID;

/** Marca un aviso como leído. */
public interface MarkDocumentExpiryAlertReadUseCase {

    DocumentExpiryAlertDetails execute(UUID alertId, UUID promoterId);
}
