package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RoomingListResponse(UUID id, UUID tourId, String hotelName, String hotelAddress, LocalDate checkInDate, LocalDate checkOutDate,
                                  List<Allotment> allotments, List<Assignment> assignments, Instant updatedAt) {

    /** @param costAmount por noche */
    @Schema(name = "RoomAllotmentResponse")
    public record Allotment(RoomType roomType, int quantity, BigDecimal costAmount, String currency) {}

    @Schema(name = "RoomAssignmentResponse")
    public record Assignment(UUID id, RoomType roomType, List<UUID> occupantIds, String roomNumber) {}
}
