package com.gresk.modules.logistics.infrastructure.persistence.repository;

import com.gresk.modules.logistics.infrastructure.persistence.entity.CrewMemberEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CrewMemberJpaRepository extends JpaRepository<CrewMemberEntity, UUID> {

    Optional<CrewMemberEntity> findByIdAndPromoterId(UUID id, UUID promoterId);

    List<CrewMemberEntity> findByIdInAndPromoterId(Collection<UUID> ids, UUID promoterId);

    Page<CrewMemberEntity> findByPromoterId(UUID promoterId, Pageable pageable);

    Page<CrewMemberEntity> findByPromoterIdAndActiveTrue(UUID promoterId, Pageable pageable);
}
