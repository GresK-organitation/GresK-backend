package com.gresk.modules.event.application.usecase;

import org.springframework.web.multipart.MultipartFile;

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
        MultipartFile coverImageFile,
        List<String> artistIds,
        // Flash Deal (opcional — null si no se configura en la creación)
        Boolean    flashDealEnabled,
        Integer    flashDealHoursThreshold,
        Integer    flashDealDiscountPercent,
        String     description
) {}
