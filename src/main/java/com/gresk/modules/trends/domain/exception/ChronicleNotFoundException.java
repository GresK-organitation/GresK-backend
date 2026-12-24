package com.gresk.modules.trends.domain.exception;

import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.shared.domain.exception.NotFoundException;

public class ChronicleNotFoundException extends NotFoundException {

    public ChronicleNotFoundException(ChronicleId id) {
        super("CHRONICLE_NOT_FOUND", "Chronicle not found: " + id.value());
    }
}
