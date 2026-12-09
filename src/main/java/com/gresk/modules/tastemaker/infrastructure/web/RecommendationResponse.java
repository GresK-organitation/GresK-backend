package com.gresk.modules.tastemaker.infrastructure.web;

public record RecommendationResponse(
        String id,
        String tastemakerId,
        String targetType,
        String targetId,
        String note,
        boolean sponsored,
        String sponsorName,
        String status,
        boolean conflictOfInterest,
        String publishedAt
) {
}
