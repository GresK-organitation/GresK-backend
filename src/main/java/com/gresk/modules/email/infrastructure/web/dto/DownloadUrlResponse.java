package com.gresk.modules.email.infrastructure.web.dto;

import java.time.Instant;

public record DownloadUrlResponse(String url, Instant expiresAt) {}
