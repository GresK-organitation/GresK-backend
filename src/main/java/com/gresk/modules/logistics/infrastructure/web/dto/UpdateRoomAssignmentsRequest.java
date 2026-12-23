package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.RoomAssignment;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateRoomAssignmentsRequest(@Size(max = 200) List<@NotNull @Valid RoomAssignmentRequest> assignments) {

    public List<RoomAssignment> toAssignments() {
        return assignments == null ? List.of() : assignments.stream().map(RoomAssignmentRequest::toAssignment).toList();
    }
}
