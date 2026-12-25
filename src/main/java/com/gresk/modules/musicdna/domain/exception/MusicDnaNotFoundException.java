package com.gresk.modules.musicdna.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import com.gresk.shared.domain.id.UserId;

/** Esa persona no tiene ADN musical calculado. */
public class MusicDnaNotFoundException extends NotFoundException {

    public MusicDnaNotFoundException(UserId userId) {
        super("MUSIC_DNA_NOT_FOUND", "No hay ADN musical de " + userId);
    }
}
