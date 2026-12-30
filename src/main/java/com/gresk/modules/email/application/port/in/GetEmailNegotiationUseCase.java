package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.ThreadNegotiation;

import java.util.Optional;
import java.util.UUID;

/** En qué punto está la negociación de la conversación de un correo. Vacío si todavía no se ha resumido. */
public interface GetEmailNegotiationUseCase {

    Optional<ThreadNegotiation> execute(UUID emailId, UUID promoterId);
}
