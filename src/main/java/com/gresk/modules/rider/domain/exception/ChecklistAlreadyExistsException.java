package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

public class ChecklistAlreadyExistsException extends ConflictException {
    public ChecklistAlreadyExistsException(String eventId) {
        super("CHECKLIST_ALREADY_EXISTS", "A checklist already exists for event: " + eventId);
    }
}
