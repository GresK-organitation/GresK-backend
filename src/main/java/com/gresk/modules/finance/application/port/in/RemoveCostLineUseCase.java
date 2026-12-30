package com.gresk.modules.finance.application.port.in;

import java.util.UUID;

/** Quita un coste previsto, salvo que ya tenga facturas. */
public interface RemoveCostLineUseCase {

    void execute(UUID planId, UUID costLineId, UUID promoterId);
}
