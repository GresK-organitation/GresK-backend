package com.gresk.modules.user.domain.port.in;

import com.gresk.modules.user.application.command.RegisterUserCommand;
import com.gresk.shared.domain.id.UserId;

public interface RegisterUserUseCase {
    UserId execute(RegisterUserCommand command);
}
