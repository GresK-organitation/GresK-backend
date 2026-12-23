package com.gresk.modules.artist.infrastructure.persistence.repository.profile;

import com.gresk.modules.artist.infrastructure.persistence.entity.profile.ArtistEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArtistJpaRepository extends JpaRepository<ArtistEntity, UUID> {

    List<ArtistEntity> findByPromoterId(UUID promoterId);

    Optional<ArtistEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    boolean existsByContactAndPromoterId(String contact, UUID promoterId);

    @Query("SELECT a FROM ArtistEntity a WHERE a.spotifyArtistId IS NOT NULL")
    List<ArtistEntity> findAllWithSpotifyId();
}
