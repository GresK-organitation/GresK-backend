package com.gresk.modules.user.application.port.in;

import com.gresk.modules.user.application.command.UpdateUserProfileCommand;

import java.util.UUID;

/** Un fan cambia su nombre, su descripción, su ciudad y sus géneros. */
public interface UpdateUserProfileUseCase {

    void execute(UUID userId, UpdateUserProfileCommand command);
}
