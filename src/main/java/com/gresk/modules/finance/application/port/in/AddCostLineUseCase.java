package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.CostLineCommand;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;

import java.util.UUID;

/** Añade un coste previsto al presupuesto. */
public interface AddCostLineUseCase {

    CostLine execute(UUID planId, UUID promoterId, CostLineCommand command);
}
