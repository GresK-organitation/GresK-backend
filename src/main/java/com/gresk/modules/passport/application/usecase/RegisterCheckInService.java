package com.gresk.modules.passport.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.passport.api.event.StampEarnedEvent;
import com.gresk.modules.passport.application.command.RegisterCheckInCommand;
import com.gresk.modules.passport.application.port.in.RegisterCheckInUseCase;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.StampArtwork;
import com.gresk.modules.passport.domain.port.out.StampRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Un sello solo sale de una entrada escaneada en la puerta, nunca de la compra. */
@Service
@RequiredArgsConstructor
@Transactional
public class RegisterCheckInService implements RegisterCheckInUseCase {

    private final StampRepository stamps;
    private final PassportLevels levels;
    private final BadgeAwards badges;
    private final EventApi events;
    private final ApplicationEventPublisher publisher;

    @Override
    public void execute(RegisterCheckInCommand command) {
        Stamp stamp = stampFor(command);
        levels.lock(command.userId());
        if (!stamps.saveIfAbsent(stamp)) return;
        levels.refresh(command.userId());
        badges.award(stamp);
        publisher.publishEvent(new StampEarnedEvent(stamp.getId(), command.userId(), command.eventId()));
    }

    private Stamp stampFor(RegisterCheckInCommand command) {
        EventView event = events.get(command.eventId());
        return Stamp.issue(command.userId(), command.ticketId(), command.eventId(), event.venue() == null ? null : event.venue().id(),
                event.totalCapacity() == null ? Stamp.UNKNOWN_CAPACITY : event.totalCapacity(),
                new StampArtwork(event.coverAssetId(), event.title(), event.venueName(), event.city(), event.date()));
    }
}
