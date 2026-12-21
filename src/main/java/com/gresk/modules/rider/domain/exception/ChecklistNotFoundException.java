package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ChecklistNotFoundException extends NotFoundException {
    public ChecklistNotFoundException(String eventId) {
        super("CHECKLIST_NOT_FOUND", "Checklist not found for event: " + eventId);
    }
}
