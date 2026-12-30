package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.CostLineCommand;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;

import java.util.UUID;

/** Cambia un coste previsto. Las facturas ya registradas guardan el importe con el que se compararon. */
public interface UpdateCostLineUseCase {

    CostLine execute(UUID planId, UUID costLineId, UUID promoterId, CostLineCommand command);
}
