package com.gresk.modules.setlist.domain.model;

import com.gresk.modules.setlist.domain.exception.SongAlreadyUpvotedException;
import com.gresk.modules.user.domain.model.UserId;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public record SetlistSong(
        SetlistSongId id,
        SongTitle title,
        String spotifyTrackId,
        UserId proposedBy,
        int position,
        Set<UserId> upvotedBy
) {
    public SetlistSong {
        Objects.requireNonNull(id, "SetlistSongId is required");
        Objects.requireNonNull(title, "SongTitle is required");
        Objects.requireNonNull(proposedBy, "proposedBy is required");
        upvotedBy = Set.copyOf(upvotedBy == null ? Set.of() : upvotedBy);
    }

    public int upvotes() {
        return upvotedBy.size();
    }

    static SetlistSong propose(SongTitle title, String spotifyTrackId, UserId proposedBy, int position) {
        return new SetlistSong(SetlistSongId.generate(), title, spotifyTrackId, proposedBy, position, Set.of());
    }

    SetlistSong upvoteBy(UserId voter) {
        if (upvotedBy.contains(voter)) {
            throw new SongAlreadyUpvotedException(
                    "User " + voter.value() + " already upvoted this song");
        }
        Set<UserId> next = new HashSet<>(upvotedBy);
        next.add(voter);
        return new SetlistSong(id, title, spotifyTrackId, proposedBy, position, next);
    }
}
