package com.gresk.modules.setlist.domain.model;

import com.gresk.modules.setlist.domain.exception.SongAlreadyUpvotedException;
import com.gresk.shared.domain.id.UserId;

import java.util.HashSet;
import java.util.Set;

/**
 * Una canción propuesta y quién la ha votado.
 *
 * @param spotifyTrackId {@code null} si se escribió a mano
 * @param position       orden en que se propuso, desde cero
 */
public record SetlistSong(SetlistSongId id, SongTitle title, String spotifyTrackId, UserId proposedBy, int position,
                          Set<UserId> upvotedBy) {

    public SetlistSong {
        upvotedBy = Set.copyOf(upvotedBy);
    }

    static SetlistSong propose(SongTitle title, String spotifyTrackId, UserId proposedBy, int position) {
        return new SetlistSong(SetlistSongId.generate(), title, spotifyTrackId, proposedBy, position, Set.of());
    }

    public int upvotes() {
        return upvotedBy.size();
    }

    SetlistSong upvoteBy(UserId voter) {
        if (upvotedBy.contains(voter)) throw new SongAlreadyUpvotedException();
        Set<UserId> voters = new HashSet<>(upvotedBy);
        voters.add(voter);
        return new SetlistSong(id, title, spotifyTrackId, proposedBy, position, voters);
    }
}
