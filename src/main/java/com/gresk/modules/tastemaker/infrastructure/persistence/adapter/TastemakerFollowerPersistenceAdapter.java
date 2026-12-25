package com.gresk.modules.tastemaker.infrastructure.persistence.adapter;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.TastemakerFollowerJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TastemakerFollowerPersistenceAdapter implements TastemakerFollowerRepository {

    private static final Sort LATEST_FIRST = Sort.by("followedAt", "tastemakerId", "userId").descending();

    private final TastemakerFollowerJpaRepository jpa;

    @Override
    @Transactional
    public void follow(TastemakerId tastemakerId, UserId userId) {
        jpa.insertIfMissing(tastemakerId.value(), userId.value(), Instant.now());
    }

    @Override
    @Transactional
    public void unfollow(TastemakerId tastemakerId, UserId userId) {
        jpa.deleteFollow(tastemakerId.value(), userId.value());
    }

    @Override
    public PageResult<UserId> findFollowers(TastemakerId tastemakerId, PageQuery page) {
        return Pages.toResult(jpa.findByTastemakerId(tastemakerId.value(), Pages.toPageable(page, LATEST_FIRST)), page,
                follower -> UserId.of(follower.getUserId()));
    }

    @Override
    public PageResult<TastemakerId> findFollowed(UserId userId, PageQuery page) {
        return Pages.toResult(jpa.findByUserId(userId.value(), Pages.toPageable(page, LATEST_FIRST)), page,
                follower -> TastemakerId.of(follower.getTastemakerId()));
    }
}
