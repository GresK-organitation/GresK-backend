package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.setlist.application.command.ProposeSetlistSongCommand;
import com.gresk.modules.setlist.application.port.in.ProposeSetlistSongUseCase;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SongTitle;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProposeSetlistSongService implements ProposeSetlistSongUseCase {

    private final SetlistRepository setlists;
    private final EventApi events;

    @Override
    public Setlist execute(ProposeSetlistSongCommand command) {
        EventId eventId = new EventId(events.get(command.eventId()).id());
        Setlist setlist = setlists.openForUpdate(eventId);
        setlist.proposeSong(UserId.of(command.proposedBy()), new SongTitle(command.artist(), command.track()), command.spotifyTrackId());
        return setlists.save(setlist);
    }
}
