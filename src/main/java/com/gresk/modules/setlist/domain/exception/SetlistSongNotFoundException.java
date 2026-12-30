package com.gresk.modules.setlist.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class SetlistSongNotFoundException extends NotFoundException {

    public SetlistSongNotFoundException() {
        super("SETLIST_SONG_NOT_FOUND", "No encontramos esta canción en el setlist.");
    }
}
