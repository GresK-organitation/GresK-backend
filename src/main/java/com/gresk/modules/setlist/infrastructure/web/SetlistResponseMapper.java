package com.gresk.modules.setlist.infrastructure.web;

import com.gresk.modules.setlist.domain.model.Setlist;
import com.gresk.modules.setlist.domain.model.SetlistSong;
import com.gresk.modules.setlist.domain.model.SetlistStatus;
import com.gresk.modules.user.domain.model.UserId;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SetlistResponseMapper {

    public SetlistResponse toResponse(Setlist setlist, String currentUserId) {
        UserId viewer = UserId.from(currentUserId);
        List<SetlistSongResponse> songs = setlist.getSongsRankedByUpvotes().stream()
                .map(song -> toSongResponse(song, viewer))
                .toList();
        return new SetlistResponse(setlist.getEventId().toString(), setlist.getStatus().name(), songs);
    }

    /** Vista vacía para un evento cuyo setlist aún no ha recibido ninguna propuesta. */
    public SetlistResponse emptyResponse(String eventId) {
        return new SetlistResponse(eventId, SetlistStatus.DRAFT.name(), List.of());
    }

    private SetlistSongResponse toSongResponse(SetlistSong song, UserId viewer) {
        return new SetlistSongResponse(
                song.id().toString(),
                song.title().artist(),
                song.title().track(),
                song.spotifyTrackId(),
                song.proposedBy().toString(),
                song.upvotes(),
                song.upvotedBy().contains(viewer)
        );
    }
}
