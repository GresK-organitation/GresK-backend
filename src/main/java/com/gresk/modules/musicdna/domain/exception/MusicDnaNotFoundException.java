package com.gresk.modules.musicdna.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class MusicDnaNotFoundException extends NotFoundException {
    public MusicDnaNotFoundException(String message) {
        super("MUSIC_DNA_NOT_FOUND", message);
    }
}
