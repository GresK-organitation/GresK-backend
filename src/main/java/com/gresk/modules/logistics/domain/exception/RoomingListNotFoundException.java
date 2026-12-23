package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

/** El reparto de habitaciones no existe o es de otra promotora. */
public class RoomingListNotFoundException extends NotFoundException {

    public RoomingListNotFoundException(UUID roomingListId) {
        super("ROOMING_LIST_NOT_FOUND", "Rooming list not found: " + roomingListId);
    }
}
