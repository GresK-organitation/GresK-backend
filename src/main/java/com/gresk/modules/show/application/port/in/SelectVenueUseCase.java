package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.command.SelectVenueCommand;
import com.gresk.modules.show.domain.model.Show;

/** Elige el recinto y uno de sus aforos, y se queda con una copia. */
public interface SelectVenueUseCase {
    Show execute(SelectVenueCommand command);
}
