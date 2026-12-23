package com.gresk.modules.curation.infrastructure.persistence.adapter;

import com.gresk.modules.curation.domain.model.CuratedListId;
import com.gresk.modules.curation.domain.port.out.ListFollowerRepository;
import com.gresk.modules.curation.infrastructure.persistence.repository.ListFollowerJpaRepository;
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
public class ListFollowerPersistenceAdapter implements ListFollowerRepository {

    private static final Sort LATEST_FIRST = Sort.by("followedAt", "userId").descending();

    private final ListFollowerJpaRepository jpa;

    @Override
    @Transactional
    public void follow(CuratedListId listId, UserId userId) {
        jpa.insertIfMissing(listId.value(), userId.value(), Instant.now());
    }

    @Override
    @Transactional
    public void unfollow(CuratedListId listId, UserId userId) {
        jpa.deleteFollow(listId.value(), userId.value());
    }

    @Override
    public PageResult<UserId> findFollowers(CuratedListId listId, PageQuery page) {
        return Pages.toResult(jpa.findByListId(listId.value(), Pages.toPageable(page, LATEST_FIRST)), page,
                follower -> UserId.of(follower.getUserId()));
    }
}
