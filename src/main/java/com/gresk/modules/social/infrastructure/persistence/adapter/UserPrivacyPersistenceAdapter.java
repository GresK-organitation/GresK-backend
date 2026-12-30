package com.gresk.modules.social.infrastructure.persistence.adapter;

import com.gresk.modules.social.domain.port.out.UserPrivacyRepository;
import com.gresk.modules.social.infrastructure.persistence.entity.UserPrivacySettingEntity;
import com.gresk.modules.social.infrastructure.persistence.repository.UserPrivacySettingJpaRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserPrivacyPersistenceAdapter implements UserPrivacyRepository {

    private final UserPrivacySettingJpaRepository jpa;

    @Override
    public boolean isPrivate(UserId userId) {
        return jpa.findById(userId.value()).map(UserPrivacySettingEntity::isPrivate).orElse(false);
    }

    @Override
    public Set<UserId> findPrivateAmong(Collection<UserId> userIds) {
        return jpa.findPrivateIds(userIds.stream().map(UserId::value).toList()).stream().map(UserId::of).collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void setPrivate(UserId userId, boolean isPrivate) {
        jpa.upsert(userId.value(), isPrivate, Instant.now());
    }
}
