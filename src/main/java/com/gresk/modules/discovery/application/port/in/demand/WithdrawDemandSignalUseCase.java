package com.gresk.modules.discovery.application.port.in.demand;

import com.gresk.modules.discovery.application.command.WithdrawDemandSignalCommand;

/** Retira el voto. No hace nada si no lo había o ya estaba retirado. */
public interface WithdrawDemandSignalUseCase {

    void execute(WithdrawDemandSignalCommand command);
}
