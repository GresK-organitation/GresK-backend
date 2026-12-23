package com.gresk.modules.social.infrastructure.persistence.adapter;

import com.gresk.modules.social.domain.port.out.UserFollowRepository;
import com.gresk.modules.social.infrastructure.persistence.entity.UserFollowId;
import com.gresk.modules.social.infrastructure.persistence.repository.UserFollowJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserFollowPersistenceAdapter implements UserFollowRepository {

    private static final Sort LATEST_FOLLOWERS = Sort.by("followedAt", "followerId").descending();
    private static final Sort LATEST_FOLLOWED = Sort.by("followedAt", "followeeId").descending();

    private final UserFollowJpaRepository jpa;

    @Override
    @Transactional
    public boolean follow(UserId followerId, UserId followeeId) {
        return jpa.insertIfMissing(followerId.value(), followeeId.value(), Instant.now()) == 1;
    }

    @Override
    @Transactional
    public boolean unfollow(UserId followerId, UserId followeeId) {
        return jpa.deleteFollow(followerId.value(), followeeId.value()) == 1;
    }

    @Override
    public boolean isFollowing(UserId followerId, UserId followeeId) {
        return jpa.existsById(new UserFollowId(followerId.value(), followeeId.value()));
    }

    @Override
    public Set<UserId> findFollowedAmong(UserId followerId, Collection<UserId> userIds) {
        return jpa.findFolloweeIds(followerId.value(), userIds.stream().map(UserId::value).toList()).stream()
                .map(UserId::of).collect(Collectors.toSet());
    }

    @Override
    public long countFollowers(UserId userId) {
        return jpa.countByFolloweeId(userId.value());
    }

    @Override
    public long countFollowing(UserId userId) {
        return jpa.countByFollowerId(userId.value());
    }

    @Override
    public PageResult<UserId> findFollowers(UserId userId, PageQuery page) {
        return Pages.toResult(jpa.findByFolloweeId(userId.value(), Pages.toPageable(page, LATEST_FOLLOWERS)), page,
                follow -> UserId.of(follow.getFollowerId()));
    }

    @Override
    public PageResult<UserId> findFollowing(UserId userId, PageQuery page) {
        return Pages.toResult(jpa.findByFollowerId(userId.value(), Pages.toPageable(page, LATEST_FOLLOWED)), page,
                follow -> UserId.of(follow.getFolloweeId()));
    }
}
