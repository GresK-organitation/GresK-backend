package com.gresk.modules.event.application.usecase;

import com.gresk.modules.event.application.dto.EventDetails;
import com.gresk.modules.event.application.port.in.GetLastMinuteEventsUseCase;
import com.gresk.modules.event.domain.port.out.EventRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetLastMinuteEventsService implements GetLastMinuteEventsUseCase {

    private static final Duration WINDOW = Duration.ofHours(48);

    private final EventRepository events;
    private final EventLineups lineups;

    @Override
    public PageResult<EventDetails> execute(PageQuery page) {
        Instant now = Instant.now();
        return lineups.of(events.findOnSaleBetween(now, now.plus(WINDOW), page));
    }
}
