package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Todos los correos de la promotora, el más reciente primero. */
public interface ListInboxUseCase {

    PageResult<EmailMessage> execute(UUID promoterId, PageQuery page);
}
