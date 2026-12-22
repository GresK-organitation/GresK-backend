package com.gresk.modules.event.application.port.in;

import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

/** Los eventos de las próximas 48 horas a los que aún les quedan plazas. */
public interface GetLastMinuteEventsUseCase {

    PageResult<EventDetails> execute(PageQuery page);
}
