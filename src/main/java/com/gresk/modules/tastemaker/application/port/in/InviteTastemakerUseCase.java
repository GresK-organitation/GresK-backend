package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.application.command.InviteTastemakerCommand;
import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;

/** Un administrador da de alta a un creador, ya verificado. */
public interface InviteTastemakerUseCase {

    TastemakerProfile execute(InviteTastemakerCommand command);
}
