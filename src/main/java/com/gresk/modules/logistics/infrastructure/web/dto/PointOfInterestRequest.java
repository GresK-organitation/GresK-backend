package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.PoiCategory;
import com.gresk.modules.logistics.domain.model.valueobject.PointOfInterest;
import com.gresk.shared.domain.valueobject.Coordinates;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Las coordenadas solo cuentan si vienen las dos. */
public record PointOfInterestRequest(@NotBlank @Size(max = 255) String name, @NotNull PoiCategory category, @Size(max = 255) String address,
                                     @DecimalMin("-90") @DecimalMax("90") Double latitude, @DecimalMin("-180") @DecimalMax("180") Double longitude,
                                     @Size(max = 2000) String notes) {

    public PointOfInterest toPlace() {
        return new PointOfInterest(name, category, address, latitude == null || longitude == null ? null : new Coordinates(latitude, longitude), notes);
    }
}
