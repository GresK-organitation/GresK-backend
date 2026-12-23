package com.gresk.modules.social.application.usecase;

import com.gresk.modules.user.api.UserApi;
import com.gresk.modules.user.api.UserView;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Los perfiles de un grupo de personas, en una sola consulta. */
@Component
@RequiredArgsConstructor
class UserDirectory {

    private final UserApi users;

    Map<UserId, UserView> byId(Collection<UserId> ids) {
        if (ids.isEmpty()) return Map.of();
        return users.findAll(ids.stream().map(UserId::value).toList()).stream()
                .collect(Collectors.toMap(user -> UserId.of(user.id()), Function.identity()));
    }
}
