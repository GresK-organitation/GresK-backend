package com.gresk.modules.setlist.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class SongAlreadyUpvotedException extends ConflictException {
    public SongAlreadyUpvotedException(String message) {
        super("SONG_ALREADY_UPVOTED", message);
    }
}
