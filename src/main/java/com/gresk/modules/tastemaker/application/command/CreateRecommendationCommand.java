package com.gresk.modules.tastemaker.application.command;

public record CreateRecommendationCommand(
        String requesterAccountId,
        String targetType,
        String targetId,
        String note,
        boolean sponsored,
        String sponsorName) {
}
