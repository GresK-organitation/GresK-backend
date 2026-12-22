package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.query.ListEventsQuery;
import com.gresk.shared.domain.PageResult;

/** Busca entre los eventos publicados. */
public interface ListEventsUseCase {

    PageResult<EventDetails> execute(ListEventsQuery query);
}
