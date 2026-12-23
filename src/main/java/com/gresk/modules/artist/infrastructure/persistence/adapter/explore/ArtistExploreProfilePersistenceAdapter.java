package com.gresk.modules.artist.infrastructure.persistence.adapter.explore;

import com.gresk.modules.artist.domain.model.explore.ArtistExploreProfile;
import com.gresk.modules.artist.domain.port.out.explore.ArtistExploreProfileRepository;
import com.gresk.modules.artist.infrastructure.persistence.entity.explore.ArtistExploreProfileEntity;
import com.gresk.modules.artist.infrastructure.persistence.repository.explore.ArtistExploreProfileJpaRepository;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ArtistExploreProfilePersistenceAdapter implements ArtistExploreProfileRepository {

    private final ArtistExploreProfileJpaRepository repository;

    @Override
    public Optional<ArtistExploreProfile> findByArtistId(ArtistId artistId) {
        return repository.findById(UUID.fromString(artistId.toString()))
                .map(e -> new ArtistExploreProfile(
                        e.isVisible(), e.getCity(), split(e.getStyleTags()), split(e.getSoundsLike())));
    }

    @Override
    public void save(ArtistId artistId, ArtistExploreProfile profile) {
        repository.save(new ArtistExploreProfileEntity(
                UUID.fromString(artistId.toString()), profile.visible(), profile.city(),
                join(profile.styleTags()), join(profile.soundsLike()), Instant.now()));
    }

    private static List<String> split(String value) {
        return value == null || value.isBlank() ? List.of() : List.of(value.split(","));
    }

    private static String join(List<String> values) {
        return values.isEmpty() ? null : String.join(",", values);
    }
}
