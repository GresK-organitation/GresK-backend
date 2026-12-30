package com.gresk.modules.setlist.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class SongAlreadyUpvotedException extends ConflictException {

    public SongAlreadyUpvotedException() {
        super("SONG_ALREADY_UPVOTED", "Ya has votado esta canción.");
    }
}
