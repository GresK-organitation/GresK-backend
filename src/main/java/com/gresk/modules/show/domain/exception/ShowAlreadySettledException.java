package com.gresk.modules.show.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class ShowAlreadySettledException extends ConflictException {
    public ShowAlreadySettledException(String showId) {
        super("SHOW_ALREADY_SETTLED", "Show is already settled: " + showId);
    }
}
