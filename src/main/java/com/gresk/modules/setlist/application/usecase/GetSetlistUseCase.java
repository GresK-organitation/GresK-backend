package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetSetlistUseCase {

    private final SetlistRepository setlistRepository;

    public Optional<Setlist> execute(String eventId) {
        return setlistRepository.findByEventId(EventId.of(eventId));
    }
}
