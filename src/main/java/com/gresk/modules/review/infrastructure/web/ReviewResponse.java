package com.gresk.modules.review.infrastructure.web;

public record ReviewResponse(
        String  reviewId,
        String  eventId,
        String  ticketId,
        String  attendanceVerification,
        int     artistRating,
        int     soundRating,
        int     ambienceRating,
        int     venueRating,
        int     setlistRating,
        int     overallRating,
        String  comment,
        String  photoUrl,
        java.util.Map<String, String> customAttributes,
        int     pointsAwarded,
        String  status,
        String  createdAt,
        int     likeCount,
        boolean likedByCurrentUser,
        String  authorId,
        String  authorName         // null en las respuestas de escritura
) {}
