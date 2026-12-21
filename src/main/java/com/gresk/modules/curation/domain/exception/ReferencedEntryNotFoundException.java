package com.gresk.modules.curation.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ReferencedEntryNotFoundException extends NotFoundException {
    public ReferencedEntryNotFoundException(String message) {
        super("REFERENCED_ENTRY_NOT_FOUND", message);
    }
}
