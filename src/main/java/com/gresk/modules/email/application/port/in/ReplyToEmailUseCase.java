package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.application.command.ReplyToEmailCommand;
import com.gresk.modules.email.domain.model.EmailMessage;

/** Contesta a un correo desde el Gmail de la promotora, en el mismo hilo. */
public interface ReplyToEmailUseCase {

    /** @return el mensaje enviado, ya guardado en la conversación */
    EmailMessage execute(ReplyToEmailCommand command);
}
