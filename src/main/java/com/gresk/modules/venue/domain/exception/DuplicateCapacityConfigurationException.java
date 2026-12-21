package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class DuplicateCapacityConfigurationException extends ConflictException {
    public DuplicateCapacityConfigurationException(String code) {
        super("DUPLICATE_CAPACITY_CONFIGURATION", "A capacity configuration with code '" + code + "' already exists for this venue", code);
    }
}
