package com.gresk.modules.tastemaker.infrastructure.web.dto;

import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.modules.tastemaker.domain.model.TastemakerType;

import java.time.Instant;
import java.util.UUID;

public record TastemakerResponse(UUID id, UUID accountId, TastemakerType type, String displayName, String bio, TastemakerStatus status,
                                 Instant createdAt, Instant verifiedAt) {}
