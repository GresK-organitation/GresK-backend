package com.gresk.modules.promoter.application.port.in;

import com.gresk.modules.promoter.application.command.RegisterPromoterCommand;

/** Crea el perfil de una cuenta de promotora recién registrada. */
public interface RegisterPromoterUseCase {

    void execute(RegisterPromoterCommand command);
}
