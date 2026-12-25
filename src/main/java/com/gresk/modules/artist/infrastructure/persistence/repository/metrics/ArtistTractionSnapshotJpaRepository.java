package com.gresk.modules.artist.infrastructure.persistence.repository.metrics;

import com.gresk.modules.artist.infrastructure.persistence.entity.metrics.ArtistTractionSnapshotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ArtistTractionSnapshotJpaRepository extends JpaRepository<ArtistTractionSnapshotEntity, UUID> {

    boolean existsByArtistIdAndSnapshotDate(UUID artistId, LocalDate snapshotDate);

    Optional<ArtistTractionSnapshotEntity> findFirstByArtistIdOrderBySnapshotDateDesc(UUID artistId);

    /** Su público por ciudad se borra en cascada en la base de datos. */
    @Modifying
    @Query(value = "DELETE FROM artist_traction_snapshot WHERE snapshot_date < :cutoff", nativeQuery = true)
    int deleteOlderThan(@Param("cutoff") LocalDate cutoff);
}
