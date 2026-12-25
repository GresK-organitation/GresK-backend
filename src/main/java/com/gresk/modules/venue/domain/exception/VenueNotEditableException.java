package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;
import com.gresk.shared.domain.id.VenueId;

public class VenueNotEditableException extends ForbiddenException {
    public VenueNotEditableException(VenueId id) {
        super("VENUE_NOT_EDITABLE", "La ficha de la sala " + id + " solo la edita el equipo de Gresk");
    }
}
