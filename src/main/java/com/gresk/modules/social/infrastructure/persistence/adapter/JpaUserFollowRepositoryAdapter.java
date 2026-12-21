package com.gresk.modules.social.infrastructure.persistence.adapter;

import com.gresk.shared.infrastructure.persistence.Pages;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.infrastructure.persistence.entity.UserFollowEntity;
import com.gresk.modules.social.infrastructure.persistence.repository.UserFollowJpaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaUserFollowRepositoryAdapter implements UserFollowRepository {

    private final UserFollowJpaRepository repo;

    @Override
    @Transactional
    public void follow(UserId followerId, UserId followeeId) {
        if (repo.existsByFollowerIdAndFolloweeId(followerId.value(), followeeId.value())) {
            return; // idempotent
        }
        repo.save(UserFollowEntity.builder()
                .followerId(followerId.value())
                .followeeId(followeeId.value())
                .followedAt(Instant.now())
                .build());
    }

    @Override
    @Transactional
    public void unfollow(UserId followerId, UserId followeeId) {
        repo.deleteByFollowerIdAndFolloweeId(followerId.value(), followeeId.value()); // idempotent
    }

    @Override
    public boolean isFollowing(UserId followerId, UserId followeeId) {
        return repo.existsByFollowerIdAndFolloweeId(followerId.value(), followeeId.value());
    }

    @Override
    public long countFollowers(UserId userId) {
        return repo.countByFolloweeId(userId.value());
    }

    @Override
    public long countFollowing(UserId userId) {
        return repo.countByFollowerId(userId.value());
    }

    @Override
    public List<UserId> findFollowerIds(UserId userId, PageQuery page) {
        return repo.findByFolloweeId(userId.value(), Pages.toPageable(page)).stream()
                .map(f -> UserId.of(f.getFollowerId()))
                .toList();
    }

    @Override
    public List<UserId> findFollowingIds(UserId userId, PageQuery page) {
        return repo.findByFollowerId(userId.value(), Pages.toPageable(page)).stream()
                .map(f -> UserId.of(f.getFolloweeId()))
                .toList();
    }
}
