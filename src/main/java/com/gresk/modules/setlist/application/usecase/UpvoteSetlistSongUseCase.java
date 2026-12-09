package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.application.port.in.UpvoteSetlistSongPort;
import com.gresk.modules.setlist.domain.exception.SetlistNotFoundException;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistSongId;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpvoteSetlistSongUseCase implements UpvoteSetlistSongPort {

    private final SetlistRepository setlistRepository;

    @Override
    @Transactional
    public Setlist execute(UpvoteSetlistSongCommand command) {
        EventId eventId = EventId.of(command.eventId());

        Setlist setlist = setlistRepository.findByEventId(eventId)
                .orElseThrow(() -> new SetlistNotFoundException(
                        "No setlist open for event: " + command.eventId()));

        setlist.upvote(SetlistSongId.of(command.songId()), UserId.from(command.userId()));

        return setlistRepository.save(setlist);
    }
}
