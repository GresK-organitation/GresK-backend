package com.gresk.modules.logistics.domain.exception;

import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import com.gresk.shared.domain.exception.BusinessRuleException;

import java.util.List;

/** No hay habitaciones para todo el grupo. */
public class InsufficientRoomAllotmentException extends BusinessRuleException {

    public InsufficientRoomAllotmentException(List<RoomType> needed) {
        super("INSUFFICIENT_ROOM_ALLOTMENT", "Not enough rooms of type " + needed);
    }
}
