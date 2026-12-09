package com.gresk.modules.social.infrastructure.web.dto;

import java.util.UUID;

public record UserSummaryResponse(UUID id, String name, String city, String avatarUrl) {}
