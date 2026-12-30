package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.command.RunViabilitySimulationCommand;
import com.gresk.modules.show.domain.model.valueobject.FinancialViabilityReport;

/** Guarda los costes e ingresos previstos y calcula si la producción es viable. */
public interface RunViabilitySimulationUseCase {
    FinancialViabilityReport execute(RunViabilitySimulationCommand command);
}
