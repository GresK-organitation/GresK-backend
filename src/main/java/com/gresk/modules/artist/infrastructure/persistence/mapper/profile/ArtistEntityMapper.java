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
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.Name;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Component
public class ArtistEntityMapper {

    public Artist toDomain(ArtistEntity entity) {
        return Artist.reconstitute(
                ArtistId.of(entity.getId().toString()),
                PromoterId.of(entity.getPromoterId().toString()),
                Name.reconstitute(entity.getName()),
                City.of(entity.getOrigin()),
                entity.getGenres(),
                AssetId.reconstitute(entity.getImageAssetId() != null ? entity.getImageAssetId() : ""),
                Description.reconstitute(entity.getBio() != null ? entity.getBio() : ""),
                entity.getStatus(),
                ArtistFee.reconstitute(entity.getFee()),
                FollowerCount.reconstitute(entity.getFollowers()),
                entity.getTags(),
                ArtistContact.reconstitute(entity.getContact()),
                SocialLinks.reconstitute(entity.getInstagramUrl(), entity.getSpotifyUrl()),
                SpotifyProfile.of(
                        entity.getSpotifyArtistId(),
                        entity.getSpotifyName(),
                        entity.getSpotifyImageUrl(),
                        entity.getSpotifyGenres() != null ? new ArrayList<>(entity.getSpotifyGenres()) : List.of()
                ),
                entity.getEventsPlayed(),
                entity.getAvgRating(),
                entity.getCreatedAt()
        );
    }

    public ArtistEntity toEntity(Artist artist) {
        return ArtistEntity.builder()
                .id(artist.getId().value())
                .promoterId(artist.getPromoterId().value())
                .name(artist.getName().value())
                .origin(artist.getOrigin().value())
                .genres(new HashSet<>(artist.getGenres()))
                .imageAssetId(artist.getImageAssetId().isEmpty() ? null : artist.getImageAssetId().value())
                .bio(artist.getBio().isEmpty() ? null : artist.getBio().value())
                .status(artist.getStatus())
                .fee(artist.getFee().isEmpty() ? null : artist.getFee().value())
                .feeMin(artist.getFee().range().map(FeeRange::min).orElse(null))
                .feeMax(artist.getFee().range().map(FeeRange::max).orElse(null))
                .followers(artist.getFollowers().isEmpty() ? null : artist.getFollowers().value())
                .tags(new HashSet<>(artist.getTags()))
                .contact(artist.getContact().value())
                .instagramUrl(artist.getSocialLinks().hasInstagram() ? artist.getSocialLinks().instagramUrl() : null)
                .spotifyUrl(artist.getSocialLinks().hasSpotify()    ? artist.getSocialLinks().spotifyUrl()   : null)
                .spotifyArtistId(artist.getSpotifyProfile().isLinked()  ? artist.getSpotifyProfile().artistId()    : null)
                .spotifyName(artist.getSpotifyProfile().isLinked()      ? artist.getSpotifyProfile().spotifyName() : null)
                .spotifyImageUrl(artist.getSpotifyProfile().isLinked()  ? artist.getSpotifyProfile().imageUrl()    : null)
                .spotifyGenres(artist.getSpotifyProfile().isLinked()    ? new ArrayList<>(artist.getSpotifyProfile().genres()) : new ArrayList<>())
                .eventsPlayed(artist.getEventsPlayed())
                .avgRating(artist.getAvgRating())
                .createdAt(artist.getCreatedAt())
                .updatedAt(Instant.now())
                .build();
    }
}
