package com.gresk.modules.social.application.dto;

import com.gresk.modules.user.api.UserView;

import java.time.Instant;

/** Una solicitud pendiente y quién la hace. */
public record FollowRequestDetails(UserView requester, Instant requestedAt) {}
