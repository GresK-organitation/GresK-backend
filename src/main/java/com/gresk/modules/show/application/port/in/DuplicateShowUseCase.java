package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.command.DuplicateShowCommand;
import com.gresk.modules.show.domain.model.Show;

/**
 * Clona la producción de un show existente (recinto+aforo, simulación P&amp;L y, si existe,
 * la ficha de venta pública) en un nuevo show BORRADOR -- pensado para promotoras con
 * producciones recurrentes (residencias, sesión semanal) que hoy tienen que re-rellenar todo
 * desde cero. Nunca copia fecha, hold, settlement ni ventas ya registradas.
 */
public interface DuplicateShowUseCase {
    Show execute(DuplicateShowCommand command);
}
