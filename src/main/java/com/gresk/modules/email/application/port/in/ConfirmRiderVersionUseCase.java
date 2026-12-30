package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailRiderVersion;

import java.util.UUID;

/** La promotora da por buena una versión que propuso la IA. */
public interface ConfirmRiderVersionUseCase {

    EmailRiderVersion execute(UUID eventId, UUID versionId, UUID promoterId);
}
