package com.gresk.modules.journal.infrastructure.adapter;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.journal.domain.port.out.EventLookupPort;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventLookupAdapter implements EventLookupPort {

    private final EventApi events;

    @Override
    public boolean existsById(EventId id) {
        return events.exists(id.value());
    }
}
