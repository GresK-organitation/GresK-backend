package com.gresk.modules.account.application.port.in;

import com.gresk.modules.account.application.command.LoginCommand;
import com.gresk.modules.account.application.dto.Session;

/** Inicio de sesión con email y contraseña. */
public interface LoginUseCase {

    Session execute(LoginCommand command);
}
