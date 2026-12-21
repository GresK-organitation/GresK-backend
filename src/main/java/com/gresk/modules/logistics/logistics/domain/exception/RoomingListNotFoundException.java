package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class RoomingListNotFoundException extends NotFoundException {
    public RoomingListNotFoundException(String roomingListId) {
        super("ROOMING_LIST_NOT_FOUND", "Rooming list not found: " + roomingListId);
    }
}
