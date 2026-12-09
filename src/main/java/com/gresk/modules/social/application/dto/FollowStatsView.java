package com.gresk.modules.social.application.dto;

public record FollowStatsView(
        long followersCount,
        long followingCount,
        boolean viewerIsFollowing,
        boolean viewerHasPendingRequest,
        boolean targetFollowsViewer
) {}
