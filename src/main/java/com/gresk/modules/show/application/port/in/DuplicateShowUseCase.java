package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.command.DuplicateShowCommand;
import com.gresk.modules.show.domain.model.Show;

/** Crea un borrador con el recinto, la simulación y la ficha de venta de otra producción. No copia ni la fecha ni el estado. */
public interface DuplicateShowUseCase {
    Show execute(DuplicateShowCommand command);
}
