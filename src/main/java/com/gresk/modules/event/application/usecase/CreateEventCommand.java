package com.gresk.modules.event.application.usecase;

import com.gresk.shared.domain.FileUpload;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CreateEventCommand(
        String     promoterId,
        String     title,
        List<String> genres,
        BigDecimal amount,
        String     currency,
        Integer    totalCapacity,
        Instant    eventDate,
        Instant    revealAt,
        String     venueId,
        FileUpload coverImageFile,
        List<String> artistIds,
        // Flash Deal (opcional — null si no se configura en la creación)
        Boolean    flashDealEnabled,
        Integer    flashDealHoursThreshold,
        Integer    flashDealDiscountPercent,
        String     description
) {}
