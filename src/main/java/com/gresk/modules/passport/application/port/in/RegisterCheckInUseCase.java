package com.gresk.modules.passport.application.port.in;

import com.gresk.modules.passport.application.command.RegisterCheckInCommand;

/** El sistema sella el pasaporte de quien ha entrado en un concierto. Repetirlo no da otro sello. */
public interface RegisterCheckInUseCase {

    void execute(RegisterCheckInCommand command);
}
