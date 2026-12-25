package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record RoomAssignmentRequest(
        @Schema(description = "El de una habitación que ya estaba. Vacío si es nueva") UUID id,
        @NotNull RoomType roomType, @NotEmpty @Size(max = 10) List<@NotNull UUID> occupantIds, @Size(max = 20) String roomNumber) {

    public RoomAssignment toAssignment() {
        return new RoomAssignment(id, roomType, occupantIds, roomNumber);
    }
}
