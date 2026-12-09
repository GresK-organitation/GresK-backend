package com.gresk.modules.passport.infrastructure.persistence.mapper;

import com.gresk.modules.passport.domain.model.Stamp;
import com.gresk.modules.passport.domain.model.valueobject.RevocationReason;
import com.gresk.modules.passport.domain.model.valueobject.StampArtwork;
import com.gresk.modules.passport.domain.model.valueobject.StampStatus;
import com.gresk.modules.passport.infrastructure.persistence.entity.PassportStampEntity;
import org.springframework.stereotype.Component;

@Component
public class StampMapper {

    public Stamp toDomain(PassportStampEntity e) {
        RevocationReason reason = e.getRevocationCode() != null
                ? RevocationReason.of(e.getRevocationCode(), e.getRevocationDetail())
                : null;
        StampArtwork artwork = new StampArtwork(e.getPosterAssetId(), e.getEventTitle(), e.getVenueName(), e.getVenueCity(), e.getEventDate());
        return Stamp.reconstitute(e.getId(), e.getUserId(), e.getTicketId(), e.getEventId(), e.getVenueId(),
                e.getVenueCapacitySnapshot(), artwork, e.getIssuedAt(), StampStatus.valueOf(e.getStatus()), reason);
    }

    public PassportStampEntity toEntity(Stamp stamp) {
        StampArtwork artwork = stamp.getArtwork();
        RevocationReason reason = stamp.getRevocationReason();
        return PassportStampEntity.builder()
                .id(stamp.getId())
                .userId(stamp.getUserId())
                .ticketId(stamp.getTicketId())
                .eventId(stamp.getEventId())
                .venueId(stamp.getVenueId())
                .venueCapacitySnapshot(stamp.getVenueCapacitySnapshot())
                .posterAssetId(artwork.posterAssetId())
                .eventTitle(artwork.eventTitle())
                .venueName(artwork.venueName())
                .venueCity(artwork.venueCity())
                .eventDate(artwork.eventDate())
                .issuedAt(stamp.getIssuedAt())
                .status(stamp.getStatus().name())
                .revocationCode(reason != null ? reason.code() : null)
                .revocationDetail(reason != null ? reason.detail() : null)
                .build();
    }
}
