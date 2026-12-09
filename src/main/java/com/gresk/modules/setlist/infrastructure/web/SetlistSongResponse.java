package com.gresk.modules.setlist.infrastructure.web;

public record SetlistSongResponse(
        String  songId,
        String  artist,
        String  track,
        String  spotifyTrackId,
        String  proposedBy,
        int     upvotes,
        boolean upvotedByCurrentUser
) {}
