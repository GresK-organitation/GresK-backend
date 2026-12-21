package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;
import java.util.UUID;

public class LineItemNotFoundException extends NotFoundException {
    public LineItemNotFoundException(UUID lineItemId) {
        super("RIDER_LINE_ITEM_NOT_FOUND", "Rider line item not found: " + lineItemId);
    }
}
