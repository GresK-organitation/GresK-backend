package com.gresk.modules.venue.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class CapacityConfigurationNotFoundException extends NotFoundException {
    public CapacityConfigurationNotFoundException(String code) {
        super("CAPACITY_CONFIGURATION_NOT_FOUND", "Capacity configuration not found: " + code);
    }
}
