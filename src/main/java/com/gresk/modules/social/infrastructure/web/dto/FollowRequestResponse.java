package com.gresk.modules.social.infrastructure.web.dto;

public record FollowRequestResponse(UserSummaryResponse requester, String requestedAt) {}
