package com.gresk.modules.venue.application.port.in;

import com.gresk.modules.venue.application.command.AddCapacityConfigurationCommand;
import com.gresk.modules.venue.domain.model.Venue;

/** Añade una forma de montar la sala, con su aforo. */
public interface AddCapacityConfigurationUseCase {

    Venue execute(AddCapacityConfigurationCommand command);
}
