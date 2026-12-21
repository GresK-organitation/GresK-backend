package com.gresk.modules.musicdna.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class MusicDnaEventNotOwnedException extends ForbiddenException {
    public MusicDnaEventNotOwnedException() {
        super("EVENT_FORBIDDEN", "El evento no pertenece a la promotora autenticada");
    }
}
