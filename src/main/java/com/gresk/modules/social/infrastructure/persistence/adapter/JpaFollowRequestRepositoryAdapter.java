package com.gresk.modules.social.infrastructure.persistence.adapter;

import com.gresk.shared.infrastructure.persistence.Pages;
import com.gresk.shared.domain.PageQuery;
import com.gresk.modules.social.domain.model.FollowRequest;
import com.gresk.modules.social.domain.model.valueobject.FollowRequestStatus;
import com.gresk.modules.social.domain.port.out.FollowRequestRepository;
import com.gresk.modules.social.infrastructure.persistence.mapper.FollowRequestMapper;
import com.gresk.modules.social.infrastructure.persistence.repository.FollowRequestJpaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaFollowRequestRepositoryAdapter implements FollowRequestRepository {

    private static final String PENDING = FollowRequestStatus.PENDING.name();

    private final FollowRequestJpaRepository repo;
    private final FollowRequestMapper mapper;

    @Override
    @Transactional
    public FollowRequest save(FollowRequest request) {
        return mapper.toDomain(repo.save(mapper.toEntity(request)));
    }

    @Override
    public Optional<FollowRequest> find(UserId requesterId, UserId targetId) {
        return repo.findByRequesterIdAndTargetId(requesterId.value(), targetId.value()).map(mapper::toDomain);
    }

    @Override
    public List<FollowRequest> findPendingIncoming(UserId targetId, PageQuery page) {
        return repo.findByTargetIdAndStatus(targetId.value(), PENDING, Pages.toPageable(page)).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long countPendingIncoming(UserId targetId) {
        return repo.countByTargetIdAndStatus(targetId.value(), PENDING);
    }

    @Override
    @Transactional
    public void delete(UserId requesterId, UserId targetId) {
        repo.deleteByRequesterIdAndTargetId(requesterId.value(), targetId.value());
    }
}
