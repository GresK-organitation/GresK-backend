package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailRiderVersion;

import java.util.Optional;
import java.util.UUID;

/** El rider de un evento: la última versión que la promotora ha dado por buena. */
public interface GetActiveRiderUseCase {

    Optional<EmailRiderVersion> execute(UUID eventId, UUID promoterId);
}
