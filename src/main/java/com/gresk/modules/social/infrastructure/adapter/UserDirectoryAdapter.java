package com.gresk.modules.social.infrastructure.adapter;

import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.social.infrastructure.persistence.SocialUserQueryRepository;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.modules.user.infrastructure.persistence.entity.UserEntity;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserDirectoryAdapter implements UserDirectoryPort {

    private final SocialUserQueryRepository repository;

    @Override
    public List<UserSummary> search(String query, PageRequest pageRequest) {
        int limit = pageRequest.getPageSize();
        long offset = (long) pageRequest.getPageNumber() * limit;
        return repository.search(query, limit, offset).stream().map(this::toSummary).toList();
    }

    @Override
    public List<UserSummary> findSummaries(List<UserId> ids) {
        List<UUID> rawIds = ids.stream().map(UserId::value).toList();
        return repository.findByIds(rawIds).stream().map(this::toSummary).toList();
    }

    @Override
    public boolean existsById(UserId id) {
        return repository.existsById(id.value());
    }

    private UserSummary toSummary(UserEntity entity) {
        return new UserSummary(
                UserId.of(entity.getId()),
                entity.getName(),
                entity.getCity(),
                AssetId.of(entity.getAvatarAssetId())
        );
    }
}
