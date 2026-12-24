package com.gresk.modules.email.domain.exception;

import com.gresk.modules.email.domain.model.EmailRiderVersionId;
import com.gresk.shared.domain.exception.NotFoundException;

public class RiderVersionNotFoundException extends NotFoundException {
    public RiderVersionNotFoundException(EmailRiderVersionId id) {
        super("RIDER_VERSION_NOT_FOUND", "Rider version not found: " + id);
    }
}
