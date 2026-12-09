package com.gresk.modules.social.application.dto;

import com.gresk.modules.social.domain.model.UserSummary;

import java.time.Instant;

public record FollowRequestView(UserSummary requester, Instant requestedAt) {}
