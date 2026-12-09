package com.gresk.modules.venue.infrastructure.web.dto;

import jakarta.validation.constraints.Email;

import java.util.List;

public record UpsertPromoterVenueProfileRequest(
        String contactName,
        String contactPhone,
        @Email String contactEmail,
        String internalNotes,
        List<String> tags
) {}
