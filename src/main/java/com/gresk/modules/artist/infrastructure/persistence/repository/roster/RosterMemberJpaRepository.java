package com.gresk.modules.artist.infrastructure.persistence.repository.roster;

import com.gresk.modules.artist.infrastructure.persistence.entity.roster.RosterMemberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RosterMemberJpaRepository extends JpaRepository<RosterMemberEntity, UUID> {

    List<RosterMemberEntity> findByArtistIdOrderByCreatedAt(UUID artistId);

    boolean existsByArtistIdAndPromoterId(UUID artistId, UUID promoterId);
}
