package com.gresk.modules.artist.infrastructure.web.mapper.profile;

import com.gresk.modules.artist.application.dto.profile.ArtistWithSummary;
import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistSummary;
import com.gresk.modules.artist.domain.model.profile.FeeRange;
import com.gresk.modules.artist.domain.model.profile.NextGig;
import com.gresk.modules.artist.domain.model.profile.SpotifyProfile;
import com.gresk.modules.artist.infrastructure.web.dto.profile.ArtistResponse;
import com.gresk.shared.domain.port.out.ImageUrlResolverPort;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ArtistWebMapper {

    private final ImageUrlResolverPort images;

    public ArtistResponse toResponse(Artist artist) {
        return toResponse(artist, null);
    }

    public ArtistResponse toResponse(ArtistWithSummary artist) {
        return toResponse(artist.artist(), toResponse(artist.summary()));
    }

    private ArtistResponse toResponse(Artist artist, ArtistResponse.ArtistActivityResponse activity) {
        SpotifyProfile spotify = artist.getSpotifyProfile();
        Optional<FeeRange> fee = artist.getFee().range();
        AssetId photo = artist.getImageAssetId();
        return new ArtistResponse(artist.getId().value(), artist.getPromoterId().value(), artist.getName().value(),
                artist.getOrigin().value(), artist.getGenres().stream().sorted().toList(),
                photo.isEmpty() ? null : images.resolveOrDefault(photo), emptyToNull(artist.getBio().value()), artist.getStatus(),
                emptyToNull(artist.getFee().value()), fee.map(FeeRange::min).orElse(null), fee.map(FeeRange::max).orElse(null),
                emptyToNull(artist.getFollowers().value()), artist.getTags().stream().sorted().toList(), artist.getContact().value(),
                emptyToNull(artist.getSocialLinks().instagramUrl()), emptyToNull(artist.getSocialLinks().spotifyUrl()),
                spotify.artistId(), spotify.spotifyName(), spotify.imageUrl(), spotify.genres(), spotify.isLinked(),
                artist.getEventsPlayed(), artist.getAvgRating(), artist.getCreatedAt(), activity);
    }

    private static ArtistResponse.ArtistActivityResponse toResponse(ArtistSummary summary) {
        NextGig next = summary.next();
        return next == null
                ? new ArtistResponse.ArtistActivityResponse(null, null, null, null, null, summary.lastEventDate(),
                        summary.pendingDocAlerts(), summary.openContracts())
                : new ArtistResponse.ArtistActivityResponse(next.kind(), next.refId(), next.title(), next.city(), next.date(),
                        summary.lastEventDate(), summary.pendingDocAlerts(), summary.openContracts());
    }

    private static String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }
}
