package com.gresk.modules.passport.infrastructure.web.dto;

import java.util.List;
import java.util.UUID;

public record PassportResponse(UUID userId, String currentLevel, List<StampResponse> stamps, List<BadgeResponse> badges) {}
