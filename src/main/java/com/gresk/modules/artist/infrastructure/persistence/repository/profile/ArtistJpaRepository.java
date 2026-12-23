package com.gresk.modules.artist.infrastructure.persistence.repository.profile;

import com.gresk.modules.artist.infrastructure.persistence.entity.profile.ArtistEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ArtistJpaRepository extends JpaRepository<ArtistEntity, UUID> {

    List<ArtistEntity> findByPromoterId(UUID promoterId);

    Optional<ArtistEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    boolean existsByContactAndPromoterId(String contact, UUID promoterId);

    @Query("SELECT a FROM ArtistEntity a WHERE a.spotifyArtistId IS NOT NULL")
    List<ArtistEntity> findAllWithSpotifyId();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM ArtistEntity a WHERE a.id = :id")
    Optional<ArtistEntity> findByIdForUpdate(@Param("id") UUID id);

    boolean existsByIdAndPromoterId(UUID id, UUID promoterId);

    @Query("SELECT a.id FROM ArtistEntity a WHERE LOWER(a.name) LIKE CONCAT('%', LOWER(:text), '%') ORDER BY a.name, a.id")
    List<UUID> findIdsByName(@Param("text") String text, Limit limit);

    @Query("SELECT a.id FROM ArtistEntity a ORDER BY a.id")
    List<UUID> findAllIds();
}
