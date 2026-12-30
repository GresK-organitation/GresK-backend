package com.gresk.modules.rider.application.port.in;

import com.gresk.modules.rider.application.command.ProposeSubstitutionCommand;
import com.gresk.modules.rider.domain.model.Rider;

/** Propone una alternativa a un ítem que no se puede conseguir. Sustituye a la que hubiera. */
public interface ProposeSubstitutionUseCase {

    Rider execute(ProposeSubstitutionCommand command);
}
