package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.valueobject.ShowDocument;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Los ficheros de todos los correos de una producción, el más reciente primero. */
public interface ListShowDocumentsUseCase {

    PageResult<ShowDocument> execute(UUID showId, UUID promoterId, PageQuery page);
}
