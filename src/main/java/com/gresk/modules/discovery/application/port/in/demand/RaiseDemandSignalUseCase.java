package com.gresk.modules.discovery.application.port.in.demand;

import com.gresk.modules.discovery.application.command.RaiseDemandSignalCommand;
import com.gresk.modules.discovery.application.dto.RaiseDemandSignalResult;

/** Pide que un artista venga a la ciudad de quien vota. Repetir un voto activo no hace nada. */
public interface RaiseDemandSignalUseCase {

    RaiseDemandSignalResult execute(RaiseDemandSignalCommand command);
}
