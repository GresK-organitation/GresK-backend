package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.TourDetails;
import com.gresk.modules.logistics.domain.model.valueobject.TourLeg;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Schema(example = """
        {"artistId": "3fa85f64-5717-4562-b3fc-2c963f66afa6", "name": "Gira de primavera", "startDate": "2027-04-01", "endDate": "2027-04-20", "legs": []}""")
public record CreateTourRequest(@NotNull UUID artistId, @NotBlank @Size(max = 255) String name, @NotNull LocalDate startDate,
                                @NotNull LocalDate endDate, @Size(max = 5000) String notes,
                                @Size(max = 200) List<@NotNull @Valid TourLegRequest> legs) {

    public TourDetails details() {
        return new TourDetails(name, startDate, endDate, notes);
    }

    public List<TourLeg> toLegs() {
        return legs == null ? List.of() : legs.stream().map(TourLegRequest::toLeg).toList();
    }
}
