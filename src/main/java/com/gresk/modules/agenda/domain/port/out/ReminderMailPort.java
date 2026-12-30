package com.gresk.modules.agenda.domain.port.out;

import com.gresk.modules.agenda.domain.model.AgendaEntry;

public interface ReminderMailPort {

    /** @throws RuntimeException si no se ha podido enviar */
    void send(AgendaEntry entry, String email);
}
