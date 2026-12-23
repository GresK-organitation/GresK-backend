package com.gresk.modules.artist.infrastructure.web.mapper.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.model.profile.FeeRange;
import com.gresk.modules.artist.infrastructure.web.dto.profile.ArtistResponse;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ArtistWebMapper {

    private final ImageUrlResolverPort imageUrlResolver;

    public ArtistResponse toResponse(Artist artist) {
        return toResponse(artist, null);
    }

    public ArtistResponse toResponse(Artist artist, ArtistSummary summary) {
        var spotify = artist.getSpotifyProfile();
        return new ArtistResponse(
                artist.getId().value().toString(),
                artist.getPromoterId().value().toString(),
                artist.getName().value(),
                artist.getOrigin().value(),
                artist.getGenres().stream().map(Enum::name).toList(),
                artist.getImageAssetId().isEmpty() ? null : imageUrlResolver.resolveOrDefault(artist.getImageAssetId()),
                artist.getBio().isEmpty()               ? null : artist.getBio().value(),
                artist.getStatus().name(),
                artist.getFee().isEmpty()               ? null : artist.getFee().value(),
                artist.getFee().range().map(FeeRange::min).orElse(null),
                artist.getFee().range().map(FeeRange::max).orElse(null),
                artist.getFollowers().isEmpty()         ? null : artist.getFollowers().value(),
                artist.getTags().stream().toList(),
                artist.getContact().value(),
                artist.getSocialLinks().hasInstagram()  ? artist.getSocialLinks().instagramUrl() : null,
                artist.getSocialLinks().hasSpotify()    ? artist.getSocialLinks().spotifyUrl()   : null,
                spotify.isLinked() ? spotify.artistId()    : null,
                spotify.isLinked() ? spotify.spotifyName() : null,
                spotify.isLinked() ? spotify.imageUrl()    : null,
                spotify.isLinked() ? spotify.genres()      : List.of(),
                spotify.isLinked(),
                artist.getEventsPlayed(),
                artist.getAvgRating(),
                artist.getCreatedAt().toString(),
                summary != null ? toSummaryResponse(summary) : null
        );
    }

    private ArtistResponse.ArtistSummaryResponse toSummaryResponse(ArtistSummary s) {
        return new ArtistResponse.ArtistSummaryResponse(
                s.nextKind(),
                s.nextRefId(),
                s.nextTitle(),
                s.nextCity(),
                s.nextDate()      != null ? s.nextDate().toString()      : null,
                s.lastEventDate() != null ? s.lastEventDate().toString() : null,
                s.pendingDocAlerts(),
                s.openContracts()
        );
    }
}
