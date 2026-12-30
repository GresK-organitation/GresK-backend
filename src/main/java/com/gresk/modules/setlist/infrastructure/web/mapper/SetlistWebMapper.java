package com.gresk.modules.setlist.infrastructure.web.mapper;

import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistSong;
import com.gresk.modules.setlist.domain.model.SetlistStatus;
import com.gresk.modules.setlist.infrastructure.web.dto.SetlistResponse;
import com.gresk.modules.setlist.infrastructure.web.dto.SetlistSongResponse;
import com.gresk.shared.domain.id.UserId;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class SetlistWebMapper {

    public SetlistResponse toResponse(Setlist setlist, UUID viewerId) {
        UserId viewer = UserId.of(viewerId);
        return new SetlistResponse(setlist.getEventId().value(), setlist.getStatus().name(),
                setlist.getSongsRankedByUpvotes().stream().map(song -> toResponse(song, viewer)).toList());
    }

    /** Un concierto para el que nadie ha propuesto nada se ve como un setlist abierto y vacío. */
    public SetlistResponse empty(UUID eventId) {
        return new SetlistResponse(eventId, SetlistStatus.DRAFT.name(), List.of());
    }

    private static SetlistSongResponse toResponse(SetlistSong song, UserId viewer) {
        return new SetlistSongResponse(song.id().value(), song.title().artist(), song.title().track(), song.spotifyTrackId(),
                song.proposedBy().value(), song.upvotes(), song.upvotedBy().contains(viewer));
    }
}
