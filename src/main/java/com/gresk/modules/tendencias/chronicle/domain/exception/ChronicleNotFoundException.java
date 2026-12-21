package com.gresk.modules.tendencias.chronicle.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ChronicleNotFoundException extends NotFoundException {
    public ChronicleNotFoundException(String message) {
        super("CHRONICLE_NOT_FOUND", message);
    }
}
