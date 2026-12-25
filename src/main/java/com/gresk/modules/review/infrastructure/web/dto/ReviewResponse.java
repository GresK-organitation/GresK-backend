package com.gresk.modules.review.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record ReviewResponse(
        UUID reviewId,
        UUID eventId,
        UUID ticketId,
        @Schema(description = "TICKET_VERIFIED si la entrada se escaneó en la puerta", example = "TICKET_VERIFIED") String attendanceVerification,
        int artistRating,
        int soundRating,
        int ambienceRating,
        int venueRating,
        int setlistRating,
        int overallRating,
        String comment,
        String photoUrl,
        Map<String, String> customAttributes,
        int pointsAwarded,
        @Schema(example = "PUBLISHED") String status,
        Instant createdAt,
        int likeCount,
        boolean likedByCurrentUser,
        UUID authorId,
        @Schema(description = "Solo en las listas de reseñas de otras personas") String authorName) {}
