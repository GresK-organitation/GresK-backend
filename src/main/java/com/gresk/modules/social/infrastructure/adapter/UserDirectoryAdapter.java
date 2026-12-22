package com.gresk.modules.social.infrastructure.adapter;

import com.gresk.modules.social.domain.model.UserSummary;
import com.gresk.modules.social.domain.port.out.UserDirectoryPort;
import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UserDirectoryAdapter implements UserDirectoryPort {

    private final UserApi users;

    @Override
    public List<UserSummary> search(String query, PageQuery page) {
        return users.search(query, page).stream().map(UserDirectoryAdapter::toSummary).toList();
    }

    @Override
    public List<UserSummary> findSummaries(List<UserId> ids) {
        return users.findAll(ids.stream().map(UserId::value).toList()).stream().map(UserDirectoryAdapter::toSummary).toList();
    }

    @Override
    public boolean existsById(UserId id) {
        return users.exists(id.value());
    }

    private static UserSummary toSummary(UserView user) {
        return new UserSummary(UserId.of(user.id()), user.name(), user.city(), AssetId.of(user.avatarAssetId()));
    }
}
