package com.gresk.modules.social.infrastructure.persistence.adapter;

import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.social.infrastructure.persistence.entity.UserPrivacySettingEntity;
import com.gresk.modules.social.infrastructure.persistence.repository.UserPrivacySettingJpaRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaUserPrivacyRepositoryAdapter implements UserPrivacyRepository {

    private final UserPrivacySettingJpaRepository repo;

    @Override
    public boolean isPrivate(UserId userId) {
        return repo.findById(userId.value()).map(UserPrivacySettingEntity::isPrivate).orElse(false);
    }

    @Override
    @Transactional
    public void setPrivate(UserId userId, boolean isPrivate) {
        UserPrivacySettingEntity entity = repo.findById(userId.value())
                .map(e -> {
                    e.setPrivate(isPrivate);
                    e.setUpdatedAt(Instant.now());
                    return e;
                })
                .orElseGet(() -> UserPrivacySettingEntity.builder()
                        .userId(userId.value())
                        .isPrivate(isPrivate)
                        .updatedAt(Instant.now())
                        .build());
        repo.save(entity);
    }
}
