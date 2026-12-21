package com.gresk.modules.setlist.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class SetlistSongNotFoundException extends NotFoundException {
    public SetlistSongNotFoundException(String message) {
        super("SETLIST_SONG_NOT_FOUND", message);
    }
}
