package com.gresk.modules.tastemaker.infrastructure.persistence.adapter;

import com.gresk.modules.tastemaker.domain.model.TastemakerId;
import com.gresk.modules.tastemaker.domain.port.out.TastemakerFollowerRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerFollowerEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.entity.TastemakerProfileEntity;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.TastemakerFollowerJpaRepository;
import com.gresk.modules.tastemaker.infrastructure.persistence.repository.TastemakerProfileJpaRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaTastemakerFollowerRepositoryAdapter implements TastemakerFollowerRepository {

    private final TastemakerFollowerJpaRepository followerRepo;
    private final TastemakerProfileJpaRepository tastemakerRepo;

    @Override
    @Transactional
    public void follow(TastemakerId tastemakerId, UserId userId) {
        if (followerRepo.existsByTastemaker_IdAndUserId(tastemakerId.value(), userId.value())) {
            return; // idempotent
        }
        TastemakerProfileEntity tastemakerRef = tastemakerRepo.getReferenceById(tastemakerId.value());
        followerRepo.save(TastemakerFollowerEntity.builder()
                .tastemaker(tastemakerRef)
                .userId(userId.value())
                .followedAt(Instant.now())
                .build());
    }

    @Override
    @Transactional
    public void unfollow(TastemakerId tastemakerId, UserId userId) {
        followerRepo.deleteByTastemaker_IdAndUserId(tastemakerId.value(), userId.value()); // idempotent
    }

    @Override
    public boolean isFollowing(TastemakerId tastemakerId, UserId userId) {
        return followerRepo.existsByTastemaker_IdAndUserId(tastemakerId.value(), userId.value());
    }

    @Override
    public long countFollowers(TastemakerId tastemakerId) {
        return followerRepo.countByTastemaker_Id(tastemakerId.value());
    }

    @Override
    public List<UserId> findFollowerUserIds(TastemakerId tastemakerId, PageRequest pageRequest) {
        return followerRepo.findByTastemaker_Id(tastemakerId.value(), pageRequest).stream()
                .map(f -> UserId.of(f.getUserId()))
                .toList();
    }

    @Override
    public List<TastemakerId> findFollowedTastemakerIds(UserId userId, PageRequest pageRequest) {
        return followerRepo.findByUserId(userId.value(), pageRequest).stream()
                .map(f -> TastemakerId.of(f.getTastemaker().getId()))
                .toList();
    }

    @Override
    public long countFollowed(UserId userId) {
        return followerRepo.countByUserId(userId.value());
    }
}
