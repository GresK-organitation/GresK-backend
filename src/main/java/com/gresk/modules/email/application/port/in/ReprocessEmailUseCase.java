package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailMessage;

import java.util.UUID;

/** La promotora pide volver a clasificar un correo que falló. */
public interface ReprocessEmailUseCase {

    EmailMessage execute(UUID emailId, UUID promoterId);
}
