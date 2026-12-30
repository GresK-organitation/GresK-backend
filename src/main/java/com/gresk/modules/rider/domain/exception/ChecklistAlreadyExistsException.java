package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.ConflictException;

import java.util.UUID;

public class ChecklistAlreadyExistsException extends ConflictException {

    public ChecklistAlreadyExistsException(UUID eventId) {
        super("CHECKLIST_ALREADY_EXISTS", "A checklist already exists for event: " + eventId);
    }
}
