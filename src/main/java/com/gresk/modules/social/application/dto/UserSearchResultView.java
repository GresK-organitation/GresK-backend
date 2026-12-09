package com.gresk.modules.social.application.dto;

import com.gresk.modules.social.domain.model.UserSummary;

public record UserSearchResultView(
        UserSummary summary,
        boolean isPrivate,
        boolean viewerIsFollowing,
        boolean viewerHasPendingRequest
) {}
