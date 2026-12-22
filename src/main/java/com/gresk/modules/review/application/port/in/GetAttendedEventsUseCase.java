package com.gresk.modules.review.application.port.in;

import com.gresk.modules.review.application.dto.AttendedEvent;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.UUID;

/** Los conciertos ya empezados para los que una persona tiene entrada, el más reciente primero, con su reseña si la hay. */
public interface GetAttendedEventsUseCase {

    PageResult<AttendedEvent> execute(UUID userId, PageQuery page);
}
