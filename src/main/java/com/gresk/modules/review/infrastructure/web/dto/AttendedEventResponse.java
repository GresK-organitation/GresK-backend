package com.gresk.modules.review.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.UUID;

public record AttendedEventResponse(
        UUID ticketId,
        UUID eventId,
        String title,
        String venue,
        String coverImageUrl,
        String genre,
        LocalDate date,
        @Schema(description = "Se puede valorar: entró y no lo ha hecho. Sin reseña las notas van a cero") boolean pending,
        UUID reviewId,
        int overallRating,
        int artistRating,
        int soundRating,
        int ambienceRating,
        int venueRating,
        int setlistRating,
        String comment,
        String photoUrl,
        int pointsAwarded,
        double communityAvgRating,
        @Schema(description = "La entrada se escaneó en la puerta") boolean checkedIn) {}
