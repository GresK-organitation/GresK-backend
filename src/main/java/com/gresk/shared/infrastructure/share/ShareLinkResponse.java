package com.gresk.shared.infrastructure.share;

import com.gresk.shared.domain.share.ShareLink;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record ShareLinkResponse(
        @Schema(description = "`null` si no se ha compartido") String token,
        @Schema(description = "`null` si no caduca") Instant expiresAt,
        boolean expired,
        int viewCount,
        Instant firstViewedAt,
        Instant lastViewedAt) {

    public static ShareLinkResponse of(ShareLink link) {
        return new ShareLinkResponse(link.token(), link.expiresAt(), link.isExpired(), link.viewCount(),
                link.firstViewedAt(), link.lastViewedAt());
    }
}
