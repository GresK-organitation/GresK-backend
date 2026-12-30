package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.application.dto.PendingRider;

import java.util.List;
import java.util.UUID;

/** Los conciertos de los próximos 30 días con cosas obligatorias sin confirmar, el más próximo primero. */
public interface GetPendingRidersUseCase {

    List<PendingRider> execute(UUID promoterId);
}
