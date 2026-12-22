package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.setlist.api.event.SetlistConfirmedEvent;
import com.gresk.modules.setlist.application.command.ConfirmSetlistCommand;
import com.gresk.modules.setlist.application.port.in.ConfirmSetlistUseCase;
import com.gresk.modules.setlist.domain.exception.SetlistNotFoundException;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ConfirmSetlistService implements ConfirmSetlistUseCase {

    private final SetlistRepository setlists;
    private final EventApi events;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Setlist execute(ConfirmSetlistCommand command) {
        EventId eventId = new EventId(events.getOwned(command.eventId(), command.promoterId()).id());
        Setlist setlist = setlists.findByEventForUpdate(eventId).orElseThrow(SetlistNotFoundException::new);
        setlist.confirm();
        Setlist saved = setlists.save(setlist);
        eventPublisher.publishEvent(new SetlistConfirmedEvent(saved.getId().value(), saved.getEventId().value(), saved.getSongs().size()));
        return saved;
    }
}
