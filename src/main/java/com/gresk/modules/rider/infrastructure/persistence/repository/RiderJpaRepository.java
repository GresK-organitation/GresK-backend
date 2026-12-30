package com.gresk.modules.rider.infrastructure.persistence.repository;

import com.gresk.modules.rider.domain.model.RiderStatus;
import com.gresk.modules.rider.infrastructure.persistence.entity.RiderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RiderJpaRepository extends JpaRepository<RiderEntity, UUID> {

    Optional<RiderEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    List<RiderEntity> findByIdInAndPromoterId(Collection<UUID> ids, UUID promoterId);

    Page<RiderEntity> findByPromoterId(UUID promoterId, Pageable page);

    Page<RiderEntity> findByPromoterIdAndArtistId(UUID promoterId, UUID artistId, Pageable page);

    Optional<RiderEntity> findFirstByArtistIdAndPromoterIdAndStatusAndArchivedFalseOrderByUpdatedAtDescIdDesc(
            UUID artistId, UUID promoterId, RiderStatus status);
}
