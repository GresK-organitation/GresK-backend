package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.GetEventUseCase;
import com.gresk.modules.event.application.query.GetEventQuery;
import com.gresk.modules.event.domain.exception.EventNotFoundException;
import com.gresk.modules.event.domain.model.EventStatus;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetEventService implements GetEventUseCase {

    private final EventRepository events;
    private final EventLineups lineups;

    @Override
    public EventDetails execute(GetEventQuery query) {
        return events.findById(new EventId(query.eventId()))
                .filter(event -> event.getStatus() != EventStatus.DRAFT || event.getPromoterId().value().equals(query.viewerId()))
                .map(lineups::of)
                .orElseThrow(() -> new EventNotFoundException(query.eventId()));
    }
}
