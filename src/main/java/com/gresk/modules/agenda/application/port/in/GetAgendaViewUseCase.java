package com.gresk.modules.agenda.application.port.in;

import com.gresk.modules.agenda.application.dto.AgendaItem;
import com.gresk.modules.agenda.application.query.AgendaViewQuery;

import java.util.List;

public interface GetAgendaViewUseCase {

    /** Por orden de comienzo. */
    List<AgendaItem> execute(AgendaViewQuery query);
}
