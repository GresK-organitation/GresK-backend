package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class ChecklistNotFoundException extends NotFoundException {

    public ChecklistNotFoundException(UUID eventId) {
        super("CHECKLIST_NOT_FOUND", "Checklist not found for event: " + eventId);
    }
}
