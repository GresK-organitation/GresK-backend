package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class VenueNotEditableException extends ForbiddenException {
    public VenueNotEditableException(String id) {
        super("VENUE_NOT_EDITABLE", "La ficha técnica del recinto " + id + " solo la puede modificar el equipo de Gresk");
    }
}
