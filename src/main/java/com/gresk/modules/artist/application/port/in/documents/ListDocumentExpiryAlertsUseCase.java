package com.gresk.modules.artist.application.port.in.documents;

import com.gresk.modules.artist.application.dto.documents.DocumentExpiryAlertDetails;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Los avisos de la promotora: primero los que están sin leer y, de ellos, los que antes caducan. */
public interface ListDocumentExpiryAlertsUseCase {

    PageResult<DocumentExpiryAlertDetails> execute(UUID promoterId, PageQuery page);
}
