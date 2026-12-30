package com.gresk.modules.social.infrastructure.web.dto;

public record FollowStatsResponse(
        long followersCount,
        long followingCount,
        boolean viewerIsFollowing,
        boolean viewerHasPendingRequest,
        boolean targetFollowsViewer
) {}
