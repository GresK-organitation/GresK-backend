package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.command.RegisterVenueCommand;
import com.gresk.modules.venue.domain.model.VenueEditor;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterVenueRequest(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String street,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(max = 100) String country,
        @DecimalMin("-90") @DecimalMax("90") Double latitude,
        @DecimalMin("-180") @DecimalMax("180") Double longitude,
        @Size(max = 255) String externalPlaceId
) {
    public RegisterVenueCommand toCommand(VenueEditor editor) {
        return new RegisterVenueCommand(editor, name, street, city, country, latitude, longitude, externalPlaceId);
    }
}
