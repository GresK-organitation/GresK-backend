package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.application.command.SaveRiderVersionCommand;
import com.gresk.modules.email.domain.model.EmailRiderVersion;

/** La promotora escribe el rider a mano: es una versión nueva y vale desde ese momento. */
public interface SaveRiderVersionUseCase {

    EmailRiderVersion execute(SaveRiderVersionCommand command);
}
