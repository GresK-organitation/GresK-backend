package com.gresk.modules.tastemaker.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class DuplicateTastemakerException extends ConflictException {
    public DuplicateTastemakerException(String message) {
        super("DUPLICATE_TASTEMAKER", message);
    }
}
