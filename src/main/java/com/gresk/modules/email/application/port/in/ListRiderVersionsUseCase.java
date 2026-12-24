package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailRiderVersion;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Todas las versiones, también las propuestas sin confirmar, la más reciente primero. */
public interface ListRiderVersionsUseCase {

    PageResult<EmailRiderVersion> execute(UUID eventId, UUID promoterId, PageQuery page);
}
