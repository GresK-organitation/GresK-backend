package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.ItinerarySegment;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateItinerarySegmentsRequest(@Size(max = 500) List<@NotNull @Valid ItinerarySegmentRequest> segments) {

    public List<ItinerarySegment> toSegments() {
        return segments == null ? List.of() : segments.stream().map(ItinerarySegmentRequest::toSegment).toList();
    }
}
