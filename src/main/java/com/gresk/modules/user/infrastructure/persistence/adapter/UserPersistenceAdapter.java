package com.gresk.modules.user.infrastructure.persistence.adapter;

import com.gresk.modules.user.domain.model.User;
import com.gresk.modules.user.domain.port.out.UserRepository;
import com.gresk.modules.user.infrastructure.persistence.entity.UserEntity;
import com.gresk.modules.user.infrastructure.persistence.mapper.UserEntityMapper;
import com.gresk.modules.user.infrastructure.persistence.repository.UserJpaRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.infrastructure.persistence.Pages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserPersistenceAdapter implements UserRepository {

    private final UserJpaRepository jpa;
    private final UserEntityMapper mapper;

    @Override
    public Optional<User> findById(UserId id) {
        return jpa.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public List<User> findAllById(Collection<UserId> ids) {
        return jpa.findByIdIn(ids.stream().map(UserId::value).toList()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsById(UserId id) {
        return jpa.existsById(id.value());
    }

    @Override
    public List<User> search(String text, PageQuery page) {
        List<UUID> ids = jpa.searchIds(text, Pages.toPageable(page));
        return jpa.findByIdIn(ids).stream()
                .sorted(Comparator.comparingInt(user -> ids.indexOf(user.getId())))
                .map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public void save(User user) {
        Optional<UserEntity> existing = jpa.findById(user.getId().value());
        if (existing.isEmpty()) {
            jpa.save(mapper.toEntity(user));
            return;
        }
        UserEntity entity = existing.get();
        entity.updateProfile(user.getName().value(), user.getDescription().value(), user.getCity().value(), user.getMusicGenres());
        entity.updateAvatar(user.getAvatarAssetId().value());
        entity.updateTier(user.getTier());
        entity.updateLoyaltyPoints(user.getLoyaltyPoints());
    }
}
