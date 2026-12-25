package com.gresk.modules.expense.application.port.in;

import java.util.UUID;

/** Copiar los costes del simulador como gastos previstos, si aún no se ha apuntado ninguno a mano. */
public interface ImportPlannedCostsUseCase {

    void execute(UUID showId, UUID promoterId);
}
