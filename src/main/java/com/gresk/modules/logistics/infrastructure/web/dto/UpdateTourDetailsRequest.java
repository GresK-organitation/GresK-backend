package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTourDetailsRequest(@NotBlank @Size(max = 255) String name, @NotNull LocalDate startDate, @NotNull LocalDate endDate,
                                       @Size(max = 5000) String notes) {

    public TourDetails details() {
        return new TourDetails(name, startDate, endDate, notes);
    }
}
