package com.gresk.modules.user.application.port.in;

import com.gresk.modules.user.application.command.RegisterUserCommand;

/** Crea el perfil de un fan recién registrado. */
public interface RegisterUserUseCase {

    void execute(RegisterUserCommand command);
}
