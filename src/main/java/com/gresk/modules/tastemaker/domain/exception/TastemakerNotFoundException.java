package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class TastemakerNotFoundException extends NotFoundException {
    public TastemakerNotFoundException(String message) {
        super("TASTEMAKER_NOT_FOUND", message);
    }
}
