package com.gresk.modules.artist.infrastructure.persistence.mapper.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.infrastructure.persistence.entity.explore.ArtistExploreProfileEntity;
import com.gresk.shared.domain.id.ArtistId;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class ArtistExploreProfileEntityMapper {

    public ArtistExploreProfile toDomain(ArtistExploreProfileEntity entity) {
        return new ArtistExploreProfile(entity.isVisible(), entity.getCity(), split(entity.getStyleTags()),
                split(entity.getSoundsLike()));
    }

    public ArtistExploreProfileEntity toEntity(ArtistId artistId, ArtistExploreProfile profile) {
        return ArtistExploreProfileEntity.builder()
                .artistId(artistId.value())
                .visible(profile.visible())
                .city(profile.city())
                .styleTags(join(profile.styleTags()))
                .soundsLike(join(profile.soundsLike()))
                .updatedAt(Instant.now())
                .build();
    }

    private static List<String> split(String value) {
        return value == null || value.isBlank() ? List.of() : List.of(value.split(","));
    }

    private static String join(List<String> values) {
        return values.isEmpty() ? null : String.join(",", values);
    }
}
