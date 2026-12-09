package com.gresk.modules.passport.infrastructure.web;

import com.gresk.modules.passport.application.dto.PassportView;
import com.gresk.modules.passport.domain.model.CulturalBadge;
import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.infrastructure.web.dto.BadgeResponse;
import com.gresk.modules.passport.infrastructure.web.dto.PassportResponse;
import com.gresk.modules.passport.infrastructure.web.dto.StampResponse;

public final class PassportResponseMapper {

    private PassportResponseMapper() {}

    public static PassportResponse toResponse(PassportView view) {
        return new PassportResponse(
                view.passport().getUserId(),
                view.passport().getCurrentLevel().name(),
                view.stamps().stream().map(PassportResponseMapper::toResponse).toList(),
                view.badges().stream().map(PassportResponseMapper::toResponse).toList()
        );
    }

    private static StampResponse toResponse(Stamp stamp) {
        var artwork = stamp.getArtwork();
        return new StampResponse(
                stamp.getId(), stamp.getEventId(), artwork.eventTitle(), artwork.posterAssetId(),
                artwork.venueName(), artwork.venueCity(),
                artwork.eventDate() != null ? artwork.eventDate().toString() : null,
                stamp.getIssuedAt().toString()
        );
    }

    private static BadgeResponse toResponse(CulturalBadge badge) {
        return new BadgeResponse(badge.getType().name(), badge.getEarnedAt().toString(), badge.getCriteriaSnapshot());
    }
}
