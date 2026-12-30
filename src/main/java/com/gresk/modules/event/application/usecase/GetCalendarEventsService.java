package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.port.in.GetCalendarEventsUseCase;
import com.gresk.modules.event.application.query.CalendarEventsQuery;
import com.gresk.modules.event.domain.model.Event;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetCalendarEventsService implements GetCalendarEventsUseCase {

    private final EventRepository events;

    @Override
    public List<Event> execute(CalendarEventsQuery query) {
        return events.findByPromoter(PromoterId.of(query.promoterId()), query.from(), query.to());
    }
}
