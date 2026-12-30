package com.gresk.modules.setlist.application.usecase;

import com.gresk.modules.setlist.application.command.UpvoteSetlistSongCommand;
import com.gresk.modules.setlist.application.port.in.UpvoteSetlistSongUseCase;
import com.gresk.modules.setlist.domain.exception.SetlistNotFoundException;
import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistSongId;
import com.gresk.modules.setlist.domain.port.out.SetlistRepository;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UpvoteSetlistSongService implements UpvoteSetlistSongUseCase {

    private final SetlistRepository setlists;

    @Override
    public Setlist execute(UpvoteSetlistSongCommand command) {
        Setlist setlist = setlists.findByEventForUpdate(new EventId(command.eventId())).orElseThrow(SetlistNotFoundException::new);
        setlist.upvote(new SetlistSongId(command.songId()), UserId.of(command.userId()));
        return setlists.save(setlist);
    }
}
