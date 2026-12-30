package com.gresk.modules.passport.infrastructure.web.mapper;

import com.gresk.modules.passport.application.dto.PassportDetails;
import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.StampArtwork;
import com.gresk.modules.passport.infrastructure.web.dto.PassportResponse;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PassportWebMapper {

    private final ImageUrlResolverPort images;

    public PassportResponse toResponse(PassportDetails details) {
        return new PassportResponse(details.passport().getUserId(), details.passport().getCurrentLevel(),
                details.stamps().stream().map(this::toResponse).toList(), details.badges().stream().map(this::toResponse).toList());
    }

    private PassportResponse.StampResponse toResponse(Stamp stamp) {
        StampArtwork artwork = stamp.getArtwork();
        return new PassportResponse.StampResponse(stamp.getId(), stamp.getEventId(), artwork.eventTitle(), artwork.posterAssetId(),
                artwork.posterAssetId() == null ? null : images.resolveOrDefault(AssetId.of(artwork.posterAssetId())),
                artwork.venueName(), artwork.venueCity(), artwork.eventDate(), stamp.getIssuedAt());
    }

    private PassportResponse.BadgeResponse toResponse(CulturalBadge badge) {
        return new PassportResponse.BadgeResponse(badge.type(), badge.earnedAt(), badge.criteria());
    }
}
