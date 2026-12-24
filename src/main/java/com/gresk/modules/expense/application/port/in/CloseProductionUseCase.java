package com.gresk.modules.expense.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

/** Cerrar una producción. Los costes salen de su registro de gastos; la promotora confirma la asistencia y los ingresos. */
public interface CloseProductionUseCase {

    void execute(UUID showId, UUID promoterId, int attendance, BigDecimal revenue);
}
