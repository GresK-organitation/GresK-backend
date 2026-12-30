package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailMessage;

import java.util.UUID;

/** Un correo entero. Uno de otra promotora no existe para esta. */
public interface GetEmailUseCase {

    EmailMessage execute(UUID emailId, UUID promoterId);
}
