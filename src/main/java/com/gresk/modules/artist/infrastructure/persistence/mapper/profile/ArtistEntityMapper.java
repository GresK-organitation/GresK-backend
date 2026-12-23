package com.gresk.modules.artist.infrastructure.persistence.mapper.profile;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.model.profile.ArtistContact;
import com.gresk.modules.artist.domain.model.profile.ArtistFee;
import com.gresk.modules.artist.domain.model.profile.FeeRange;
import com.gresk.modules.artist.domain.model.profile.FollowerCount;
import com.gresk.modules.artist.domain.model.profile.SocialLinks;
import com.gresk.modules.artist.domain.model.profile.SpotifyProfile;
import com.gresk.modules.artist.infrastructure.persistence.entity.profile.ArtistEntity;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Name;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Component
public class ArtistEntityMapper {

    public Artist toDomain(ArtistEntity entity) {
        return Artist.reconstitute(ArtistId.of(entity.getId()), PromoterId.of(entity.getPromoterId()), Name.reconstitute(entity.getName()),
                City.of(entity.getOrigin()), entity.getGenres(), AssetId.reconstitute(entity.getImageAssetId()),
                Description.reconstitute(entity.getBio()), entity.getStatus(), ArtistFee.of(entity.getFee()),
                FollowerCount.of(entity.getFollowers()), entity.getTags(), ArtistContact.of(entity.getContact()),
                SocialLinks.of(entity.getInstagramUrl(), entity.getSpotifyUrl()),
                SpotifyProfile.of(entity.getSpotifyArtistId(), entity.getSpotifyName(), entity.getSpotifyImageUrl(),
                        List.copyOf(entity.getSpotifyGenres())),
                entity.getEventsPlayed(), entity.getAvgRating(), entity.getCreatedAt());
    }

    public ArtistEntity toEntity(Artist artist) {
        Optional<FeeRange> fee = artist.getFee().range();
        SpotifyProfile spotify = artist.getSpotifyProfile();
        return ArtistEntity.builder()
                .id(artist.getId().value())
                .promoterId(artist.getPromoterId().value())
                .name(artist.getName().value())
                .origin(artist.getOrigin().value())
                .genres(new HashSet<>(artist.getGenres()))
                .imageAssetId(emptyToNull(artist.getImageAssetId().value()))
                .bio(emptyToNull(artist.getBio().value()))
                .status(artist.getStatus())
                .fee(emptyToNull(artist.getFee().value()))
                .feeMin(fee.map(FeeRange::min).orElse(null))
                .feeMax(fee.map(FeeRange::max).orElse(null))
                .followers(emptyToNull(artist.getFollowers().value()))
                .tags(new HashSet<>(artist.getTags()))
                .contact(artist.getContact().value())
                .instagramUrl(emptyToNull(artist.getSocialLinks().instagramUrl()))
                .spotifyUrl(emptyToNull(artist.getSocialLinks().spotifyUrl()))
                .spotifyArtistId(spotify.artistId())
                .spotifyName(spotify.spotifyName())
                .spotifyImageUrl(spotify.imageUrl())
                .spotifyGenres(new HashSet<>(spotify.genres()))
                .eventsPlayed(artist.getEventsPlayed())
                .avgRating(artist.getAvgRating())
                .createdAt(artist.getCreatedAt())
                .updatedAt(artist.getCreatedAt())
                .build();
    }

    private static String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }
}
