package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;
import java.util.UUID;

public class SubstitutionNotProposedException extends ConflictException {
    public SubstitutionNotProposedException(UUID lineItemId) {
        super("SUBSTITUTION_NOT_PROPOSED", "No substitution has been proposed for line item: " + lineItemId);
    }
}
