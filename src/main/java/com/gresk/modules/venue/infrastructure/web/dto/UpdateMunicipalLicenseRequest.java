package com.gresk.modules.venue.infrastructure.web.dto;

import com.gresk.modules.venue.application.command.UpdateMunicipalLicenseCommand;
import com.gresk.modules.venue.domain.model.valueobject.LicenseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateMunicipalLicenseRequest(
        @NotBlank @Size(max = 100) String licenseNumber,
        @NotNull LicenseType type,
        @NotBlank @Size(max = 255) String issuingAuthority,
        @NotNull LocalDate validFrom,
        @NotNull LocalDate validUntil
) {
    public UpdateMunicipalLicenseCommand toCommand(UUID venueId) {
        return new UpdateMunicipalLicenseCommand(venueId, licenseNumber, type, issuingAuthority, validFrom, validUntil);
    }
}
