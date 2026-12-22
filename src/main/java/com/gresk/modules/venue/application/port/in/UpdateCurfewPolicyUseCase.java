package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.command.UpdateCurfewPolicyCommand;
import com.gresk.modules.venue.domain.model.Venue;

/** Cambia la hora límite y el ruido máximo. */
public interface UpdateCurfewPolicyUseCase {

    Venue execute(UpdateCurfewPolicyCommand command);
}
