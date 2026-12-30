package com.gresk.modules.logistics.application.dto;

import com.gresk.modules.logistics.domain.model.valueobject.RoomType;

import java.util.List;

/** Una habitación para la recepción del hotel. @param occupantNames el id de quien ya no esté en el grupo */
public record RoomOccupancy(RoomType roomType, String roomNumber, List<String> occupantNames) {}
