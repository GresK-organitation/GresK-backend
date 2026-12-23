package com.gresk.modules.discovery.infrastructure.web.dto;

import java.util.UUID;

public record DemandSummaryResponse(UUID artistId, long totalActive) {}
