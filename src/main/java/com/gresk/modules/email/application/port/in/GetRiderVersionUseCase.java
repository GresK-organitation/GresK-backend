package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.domain.model.EmailRiderVersion;

import java.util.UUID;

/** Una versión del rider y qué cambia respecto a la anterior. */
public interface GetRiderVersionUseCase {

    EmailRiderVersion execute(UUID eventId, UUID versionId, UUID promoterId);
}
