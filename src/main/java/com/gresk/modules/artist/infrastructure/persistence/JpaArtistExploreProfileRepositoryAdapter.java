package com.gresk.modules.artist.infrastructure.persistence;

import com.gresk.modules.artist.domain.model.ArtistExploreProfile;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.port.out.ArtistExploreProfileRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JpaArtistExploreProfileRepositoryAdapter implements ArtistExploreProfileRepositoryPort {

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
