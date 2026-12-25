package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Los correos vinculados a un evento, el más reciente primero. */
public interface ListEventEmailsUseCase {

    PageResult<EmailMessage> execute(UUID eventId, UUID promoterId, PageQuery page);
}
