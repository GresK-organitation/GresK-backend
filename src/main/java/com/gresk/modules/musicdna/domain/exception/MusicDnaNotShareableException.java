package com.gresk.modules.musicdna.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

/** Todavía no hay ADN musical, o no hay bastantes conciertos para que la represente. */
public class MusicDnaNotShareableException extends ConflictException {

    public MusicDnaNotShareableException() {
        super("MUSIC_DNA_NOT_SHAREABLE", "Hacen falta más conciertos documentados para compartir el ADN musical");
    }
}
