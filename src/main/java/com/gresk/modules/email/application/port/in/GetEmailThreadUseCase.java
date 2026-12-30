package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailMessage;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** La conversación de un correo, con lo recibido y lo enviado, el mensaje más antiguo primero. */
public interface GetEmailThreadUseCase {

    PageResult<EmailMessage> execute(UUID emailId, UUID promoterId, PageQuery page);
}
