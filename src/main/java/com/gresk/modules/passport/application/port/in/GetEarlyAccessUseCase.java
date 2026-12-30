package com.gresk.modules.passport.application.port.in;

import com.gresk.modules.passport.application.dto.EarlyAccessDetails;

import java.util.Optional;
import java.util.UUID;

/** El acceso anticipado de un evento. Vacío si nunca se ha configurado. */
public interface GetEarlyAccessUseCase {

    /** @param viewerId quien pregunta, o {@code null} sin sesión */
    Optional<EarlyAccessDetails> execute(UUID eventId, UUID viewerId);
}
