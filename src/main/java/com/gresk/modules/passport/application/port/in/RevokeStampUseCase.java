package com.gresk.modules.passport.application.port.in;

import com.gresk.modules.passport.application.command.RevokeStampCommand;

/** Un administrador retira un sello, por fraude o una disputa. */
public interface RevokeStampUseCase {

    void execute(RevokeStampCommand command);
}
