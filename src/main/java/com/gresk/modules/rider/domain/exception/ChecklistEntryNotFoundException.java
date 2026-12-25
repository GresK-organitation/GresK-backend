package com.gresk.modules.rider.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class ChecklistEntryNotFoundException extends NotFoundException {

    public ChecklistEntryNotFoundException(UUID entryId) {
        super("CHECKLIST_ENTRY_NOT_FOUND", "Checklist entry not found: " + entryId);
    }
}
