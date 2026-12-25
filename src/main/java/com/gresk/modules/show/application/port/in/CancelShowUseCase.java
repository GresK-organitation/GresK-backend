package com.gresk.modules.show.application.port.in;

import com.gresk.modules.show.application.command.CancelShowCommand;
import com.gresk.modules.show.domain.model.Show;

/** Cancela una producción que aún no ha empezado y apunta el motivo en la bitácora. */
public interface CancelShowUseCase {
    Show execute(CancelShowCommand command);
}
