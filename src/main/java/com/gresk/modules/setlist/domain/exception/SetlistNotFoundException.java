package com.gresk.modules.setlist.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

/** Nadie ha propuesto todavía ninguna canción para ese concierto. */
public class SetlistNotFoundException extends NotFoundException {

    public SetlistNotFoundException() {
        super("SETLIST_NOT_FOUND", "No encontramos este setlist.");
    }
}
