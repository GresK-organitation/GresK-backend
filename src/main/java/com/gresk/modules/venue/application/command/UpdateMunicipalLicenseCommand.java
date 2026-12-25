package com.gresk.modules.venue.application.command;

import com.gresk.modules.venue.domain.model.valueobject.LicenseType;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateMunicipalLicenseCommand(
        UUID venueId,
        String licenseNumber,
        LicenseType type,
        String issuingAuthority,
        LocalDate validFrom,
        LocalDate validUntil
) {
}
