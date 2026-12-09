package com.gresk.modules.musicdna.domain.exception;

public class MusicDnaEventNotOwnedException extends RuntimeException {
    public MusicDnaEventNotOwnedException() {
        super("El evento no pertenece a la promotora autenticada");
    }
}
