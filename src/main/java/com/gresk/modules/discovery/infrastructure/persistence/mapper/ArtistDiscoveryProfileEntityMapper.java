package com.gresk.modules.discovery.infrastructure.persistence.mapper;

import com.gresk.modules.discovery.domain.model.profile.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.profile.CommunitySignals;
import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;
import com.gresk.modules.discovery.domain.model.profile.NextConcert;
import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.modules.discovery.infrastructure.persistence.entity.ArtistDiscoveryProfileEntity;
import com.gresk.shared.domain.id.ArtistId;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ArtistDiscoveryProfileEntityMapper {

    public ArtistDiscoveryProfile toDomain(ArtistDiscoveryProfileEntity e) {
        return new ArtistDiscoveryProfile(ArtistId.of(e.getArtistId()), SizeTier.valueOf(e.getSizeTier()), e.getSpotifyPopularity(),
                new CommunitySignals(e.getGreskReviewCount(), e.getGreskVerifiedAttendees(), e.getKnownByCount()),
                e.getGreskDemandCount(), e.getGreskScore(),
                e.isHasUpcomingEvents() ? new NextConcert(e.getNextEventDate(), e.getNextEventCity()) : null,
                e.getMusicBrainzId() == null ? null
                        : new MusicBrainzArtistInfo(e.getMusicBrainzId(), e.getMbCountry(), e.getMbCity(), e.getMbBeginYear()),
                e.getFirstDiscoveredAt(), e.getCalculatedAt());
    }

    public ArtistDiscoveryProfileEntity toEntity(ArtistDiscoveryProfile profile) {
        ArtistDiscoveryProfileEntity.ArtistDiscoveryProfileEntityBuilder entity = ArtistDiscoveryProfileEntity.builder()
                .id(UUID.randomUUID())
                .artistId(profile.artistId().value())
                .sizeTier(profile.sizeTier().name())
                .spotifyPopularity(profile.spotifyPopularity())
                .greskReviewCount(profile.community().reviews())
                .greskVerifiedAttendees(profile.community().verifiedAttendees())
                .knownByCount(profile.community().knownBy())
                .greskDemandCount(profile.demand())
                .greskScore(profile.greskScore())
                .firstDiscoveredAt(profile.firstDiscoveredAt())
                .calculatedAt(profile.calculatedAt());
        if (profile.nextConcert() != null) {
            entity.hasUpcomingEvents(true).nextEventDate(profile.nextConcert().date()).nextEventCity(profile.nextConcert().city());
        }
        if (profile.musicBrainz() != null) {
            entity.musicBrainzId(profile.musicBrainz().id()).mbCountry(profile.musicBrainz().country())
                    .mbCity(profile.musicBrainz().city()).mbBeginYear(profile.musicBrainz().beginYear());
        }
        return entity.build();
    }
}
