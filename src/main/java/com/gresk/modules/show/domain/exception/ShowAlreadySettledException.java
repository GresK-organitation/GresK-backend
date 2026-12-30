package com.gresk.modules.show.domain.exception;

import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.shared.domain.exception.ConflictException;

public class ShowAlreadySettledException extends ConflictException {

    public ShowAlreadySettledException(ShowId id) {
        super("SHOW_ALREADY_SETTLED", "La producción ya está liquidada: " + id);
    }
}
