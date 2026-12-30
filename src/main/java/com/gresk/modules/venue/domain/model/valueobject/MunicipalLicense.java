package com.gresk.modules.venue.domain.model.valueobject;

import com.gresk.modules.venue.domain.exception.InvalidVenueDataException;

import java.time.LocalDate;

public record MunicipalLicense(
        String licenseNumber,
        LicenseType type,
        String issuingAuthority,
        LocalDate validFrom,
        LocalDate validUntil
) {

    public MunicipalLicense {
        if (licenseNumber == null || licenseNumber.isBlank()) {
            throw new InvalidVenueDataException("Falta el número de la licencia.");
        }
        if (type == null) {
            throw new InvalidVenueDataException("Falta el tipo de licencia.");
        }
        if (issuingAuthority == null || issuingAuthority.isBlank()) {
            throw new InvalidVenueDataException("Falta el organismo que emite la licencia.");
        }
        if (validFrom == null || validUntil == null || !validUntil.isAfter(validFrom)) {
            throw new InvalidVenueDataException("La licencia tiene que caducar después de empezar a valer.");
        }
    }

    public boolean isValidOn(LocalDate date) {
        return !date.isBefore(validFrom) && !date.isAfter(validUntil);
    }
}
