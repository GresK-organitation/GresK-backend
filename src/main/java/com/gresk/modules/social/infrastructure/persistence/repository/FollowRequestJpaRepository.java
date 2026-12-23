package com.gresk.modules.social.infrastructure.persistence.repository;

import com.gresk.modules.social.domain.model.FollowRequestStatus;
import com.gresk.modules.social.infrastructure.persistence.entity.FollowRequestEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FollowRequestJpaRepository extends JpaRepository<FollowRequestEntity, UUID> {

    Optional<FollowRequestEntity> findByRequesterIdAndTargetId(UUID requesterId, UUID targetId);

    Page<FollowRequestEntity> findByTargetIdAndStatus(UUID targetId, FollowRequestStatus status, Pageable page);

    @Query("SELECT r.targetId FROM FollowRequestEntity r WHERE r.requesterId = :requester AND r.targetId IN :targets AND r.status = :status")
    List<UUID> findTargetIds(@Param("requester") UUID requesterId, @Param("targets") Collection<UUID> targetIds,
                             @Param("status") FollowRequestStatus status);

    void deleteByRequesterIdAndTargetIdAndStatus(UUID requesterId, UUID targetId, FollowRequestStatus status);
}
