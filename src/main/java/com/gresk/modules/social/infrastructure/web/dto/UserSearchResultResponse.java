package com.gresk.modules.social.infrastructure.web.dto;

public record UserSearchResultResponse(
        UserSummaryResponse user,
        boolean isPrivate,
        boolean viewerIsFollowing,
        boolean viewerHasPendingRequest
) {}
