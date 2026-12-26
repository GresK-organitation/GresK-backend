package com.gresk.modules.event.application.port.in;

import java.util.UUID;

/** Cancela un evento de una promotora y avisa a los demás módulos. Si ya estaba cancelado, no hace nada. */
public interface CancelEventUseCase {

    void execute(UUID eventId, UUID promoterId);
}
