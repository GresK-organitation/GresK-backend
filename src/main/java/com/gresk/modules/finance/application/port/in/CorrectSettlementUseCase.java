package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.CorrectSettlementCommand;
import com.gresk.modules.finance.application.dto.SettlementDetails;

/**
 * Sustituye una liquidación sin pagar por otra con los datos corregidos: anula la anterior y su acuerdo, y calcula un borrador nuevo. O
 * se hace todo o no cambia nada.
 */
public interface CorrectSettlementUseCase {

    /** @return la nueva, en borrador */
    SettlementDetails execute(CorrectSettlementCommand command);
}
