package com.gresk.modules.tastemaker.application.command;

public record PublishRecommendationCommand(String recommendationId, String requesterAccountId) {
}
