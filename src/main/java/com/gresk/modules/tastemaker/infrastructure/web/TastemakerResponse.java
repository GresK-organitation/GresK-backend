package com.gresk.modules.tastemaker.infrastructure.web;

public record TastemakerResponse(
        String id,
        String accountId,
        String type,
        String displayName,
        String bio,
        String status,
        String createdAt,
        String verifiedAt
) {
}
