package com.gresk.modules.musicdna.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class MusicDnaNotShareableException extends ConflictException {
    public MusicDnaNotShareableException(String message) {
        super("MUSIC_DNA_NOT_SHAREABLE", message);
    }
}
