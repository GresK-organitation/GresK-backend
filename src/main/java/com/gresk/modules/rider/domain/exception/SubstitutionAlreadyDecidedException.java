package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class SubstitutionAlreadyDecidedException extends ConflictException {

    public SubstitutionAlreadyDecidedException() {
        super("SUBSTITUTION_ALREADY_DECIDED", "Substitution already decided");
    }
}
