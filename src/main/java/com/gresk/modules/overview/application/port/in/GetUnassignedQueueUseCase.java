package com.gresk.modules.overview.application.port.in;

import com.gresk.modules.overview.domain.model.UnassignedQueue;

import java.util.UUID;

/** Los correos y contratos que la promotora aún no ha asignado: los 100 últimos de cada, y cuántos hay en total. */
public interface GetUnassignedQueueUseCase {

    UnassignedQueue execute(UUID promoterId);
}
