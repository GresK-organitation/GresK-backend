package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class RiderLineItemNotFoundException extends NotFoundException {

    public RiderLineItemNotFoundException(UUID itemId) {
        super("RIDER_LINE_ITEM_NOT_FOUND", "Rider line item not found: " + itemId);
    }
}
