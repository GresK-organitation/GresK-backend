package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.application.command.HandleCalendarWebhookCommand;

public interface HandleCalendarWebhookUseCase {

    /** Comprueba el aviso antes de volver y sincroniza después, en segundo plano. */
    void execute(HandleCalendarWebhookCommand command);
}
