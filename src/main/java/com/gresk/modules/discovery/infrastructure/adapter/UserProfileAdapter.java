package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.discovery.domain.port.out.UserLocation;
import com.gresk.modules.discovery.domain.port.out.UserProfilePort;
import com.gresk.modules.user.api.UserApi;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserProfileAdapter implements UserProfilePort {

    private final UserApi users;

    @Override
    public Optional<UserLocation> findLocationByUserId(UserId userId) {
        // El país no se conoce en `users` (texto libre de ciudad únicamente).
        return users.find(userId.value()).map(user -> new UserLocation(user.city(), null));
    }
}
