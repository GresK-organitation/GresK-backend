package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateTourLegsRequest(@Size(max = 200) List<@NotNull @Valid TourLegRequest> legs) {

    public List<TourLeg> toLegs() {
        return legs == null ? List.of() : legs.stream().map(TourLegRequest::toLeg).toList();
    }
}
