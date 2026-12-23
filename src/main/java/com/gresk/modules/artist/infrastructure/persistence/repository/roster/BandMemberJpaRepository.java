package com.gresk.modules.artist.infrastructure.persistence.repository.roster;

import com.gresk.modules.artist.infrastructure.persistence.entity.roster.BandMemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BandMemberJpaRepository extends JpaRepository<BandMemberEntity, UUID> {

    List<BandMemberEntity> findByArtistIdOrderByCreatedAt(UUID artistId);

    @Query("SELECT DISTINCT m.id FROM BandMemberEntity m JOIN m.documents d WHERE m.active AND d.expiryDate <= :day")
    List<UUID> findIdsWithDocumentsExpiringBy(@Param("day") LocalDate day);
}
