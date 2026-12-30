package com.gresk.modules.social.infrastructure.persistence.adapter;

import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.model.FollowRequestStatus;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.infrastructure.persistence.entity.FollowRequestEntity;
import com.gresk.modules.social.infrastructure.persistence.mapper.FollowRequestEntityMapper;
import com.gresk.modules.social.infrastructure.persistence.repository.FollowRequestJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FollowRequestPersistenceAdapter implements FollowRequestRepository {

    private static final Sort LATEST_FIRST = Sort.by("requestedAt", "id").descending();

    private final FollowRequestJpaRepository jpa;
    private final FollowRequestEntityMapper mapper;

    @Override
    @Transactional
    public FollowRequest save(FollowRequest request) {
        FollowRequestEntity changed = mapper.toEntity(request);
        FollowRequestEntity saved = jpa.findById(changed.getId()).orElse(changed);
        if (saved != changed) saved.update(changed);
        return mapper.toDomain(jpa.save(saved));
    }

    @Override
    public Optional<FollowRequest> find(UserId requesterId, UserId targetId) {
        return jpa.findByRequesterIdAndTargetId(requesterId.value(), targetId.value()).map(mapper::toDomain);
    }

    @Override
    public PageResult<FollowRequest> findPendingFor(UserId targetId, PageQuery page) {
        return Pages.toResult(jpa.findByTargetIdAndStatus(targetId.value(), FollowRequestStatus.PENDING, Pages.toPageable(page, LATEST_FIRST)),
                page, mapper::toDomain);
    }

    @Override
    public Set<UserId> findPendingTargets(UserId requesterId, Collection<UserId> targetIds) {
        return jpa.findTargetIds(requesterId.value(), targetIds.stream().map(UserId::value).toList(), FollowRequestStatus.PENDING).stream()
                .map(UserId::of).collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void deletePending(UserId requesterId, UserId targetId) {
        jpa.deleteByRequesterIdAndTargetIdAndStatus(requesterId.value(), targetId.value(), FollowRequestStatus.PENDING);
    }
}
