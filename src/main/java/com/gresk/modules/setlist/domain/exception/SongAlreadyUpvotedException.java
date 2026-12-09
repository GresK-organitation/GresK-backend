package com.gresk.modules.setlist.domain.exception;

public class SongAlreadyUpvotedException extends RuntimeException {
    public SongAlreadyUpvotedException(String message) {
        super(message);
    }
}
