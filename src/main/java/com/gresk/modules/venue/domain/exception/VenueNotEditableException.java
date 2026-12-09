package com.gresk.modules.venue.domain.exception;

public class VenueNotEditableException extends RuntimeException {
    public VenueNotEditableException(String id) {
        super("La ficha técnica del recinto " + id + " solo la puede modificar el equipo de Gresk");
    }
}
