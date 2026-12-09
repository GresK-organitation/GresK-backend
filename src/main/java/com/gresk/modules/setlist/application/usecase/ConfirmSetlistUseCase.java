package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.application.event.SetlistConfirmedEvent;
import com.gresk.modules.setlist.application.port.in.ConfirmSetlistPort;
import com.gresk.modules.setlist.domain.exception.SetlistNotFoundException;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConfirmSetlistUseCase implements ConfirmSetlistPort {

    private final SetlistRepository setlistRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public Setlist execute(ConfirmSetlistCommand command) {
        EventId eventId = EventId.of(command.eventId());

        Setlist setlist = setlistRepository.findByEventId(eventId)
                .orElseThrow(() -> new SetlistNotFoundException(
                        "No setlist open for event: " + command.eventId()));

        setlist.confirm();
        Setlist saved = setlistRepository.save(setlist);

        eventPublisher.publishEvent(new SetlistConfirmedEvent(
                saved.getId().value(), saved.getEventId().value(), saved.getSongs().size()));

        return saved;
    }
}
