package com.gresk.modules.email.application.port.in;

import com.gresk.modules.email.application.command.LinkEmailCommand;
import com.gresk.modules.email.domain.model.EmailMessage;

import java.util.UUID;

/** Dice a qué producción pertenece un correo. El resto de su conversación le sigue, salvo lo que ya estuviera asignado a otro sitio. */
public interface LinkEmailUseCase {

    EmailMessage link(LinkEmailCommand command);

    /** Lo devuelve a la cola de pendientes. */
    EmailMessage unlink(UUID emailId, UUID promoterId);
}
