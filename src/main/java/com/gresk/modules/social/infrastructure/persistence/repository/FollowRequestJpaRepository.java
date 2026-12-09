package com.gresk.modules.social.infrastructure.persistence.repository;

import com.gresk.modules.social.infrastructure.persistence.entity.FollowRequestEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FollowRequestJpaRepository extends JpaRepository<FollowRequestEntity, UUID> {

    Optional<FollowRequestEntity> findByRequesterIdAndTargetId(UUID requesterId, UUID targetId);

    List<FollowRequestEntity> findByTargetIdAndStatus(UUID targetId, String status, Pageable pageable);

    long countByTargetIdAndStatus(UUID targetId, String status);

    @Transactional
    void deleteByRequesterIdAndTargetId(UUID requesterId, UUID targetId);
}
