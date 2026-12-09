package com.gresk.modules.social.infrastructure.persistence.repository;

import com.gresk.modules.social.infrastructure.persistence.entity.UserFollowEntity;
import com.gresk.modules.social.infrastructure.persistence.entity.UserFollowId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface UserFollowJpaRepository extends JpaRepository<UserFollowEntity, UserFollowId> {

    boolean existsByFollowerIdAndFolloweeId(UUID followerId, UUID followeeId);

    @Transactional
    void deleteByFollowerIdAndFolloweeId(UUID followerId, UUID followeeId);

    long countByFolloweeId(UUID followeeId);

    long countByFollowerId(UUID followerId);

    List<UserFollowEntity> findByFolloweeId(UUID followeeId, Pageable pageable);

    List<UserFollowEntity> findByFollowerId(UUID followerId, Pageable pageable);
}
