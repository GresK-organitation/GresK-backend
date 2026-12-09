package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.application.port.in.ProposeSetlistSongPort;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SongTitle;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProposeSetlistSongUseCase implements ProposeSetlistSongPort {

    private final SetlistRepository setlistRepository;

    @Override
    @Transactional
    public Setlist execute(ProposeSetlistSongCommand command) {
        EventId eventId = EventId.of(command.eventId());
        UserId  userId  = UserId.from(command.proposedBy());

        Setlist setlist = setlistRepository.findByEventId(eventId)
                .orElseGet(() -> Setlist.openFor(eventId));

        setlist.proposeSong(userId, SongTitle.of(command.artist(), command.track()),
                command.spotifyTrackId());

        return setlistRepository.save(setlist);
    }
}
