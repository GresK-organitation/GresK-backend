package com.gresk.modules.agenda.application.port.in;

import java.util.UUID;

public interface DisconnectCalendarUseCase {

    void execute(UUID accountId, UUID promoterId);
}
