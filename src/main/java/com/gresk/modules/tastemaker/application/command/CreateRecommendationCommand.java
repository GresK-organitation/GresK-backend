package com.gresk.modules.tastemaker.application.command;

import com.gresk.modules.tastemaker.domain.model.RecommendationTargetType;

import java.util.UUID;

/** @param sponsorName quién la patrocina; solo si está patrocinada */
public record CreateRecommendationCommand(UUID accountId, RecommendationTargetType targetType, UUID targetId, String note, boolean sponsored,
                                          String sponsorName) {}
