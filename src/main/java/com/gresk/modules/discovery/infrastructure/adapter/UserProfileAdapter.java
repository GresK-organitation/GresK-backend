package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.discovery.domain.port.out.UserLocation;
import com.gresk.modules.discovery.domain.port.out.UserProfilePort;
import com.gresk.modules.user.domain.model.UserId;
import com.gresk.modules.user.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserProfileAdapter implements UserProfilePort {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    public Optional<String> findCityByUserId(UserId userId) {
        return userRepositoryPort.findById(userId).map(user -> user.getCity().value());
    }

    @Override
    public Optional<UserLocation> findLocationByUserId(UserId userId) {
        // El país no se conoce en `users` (texto libre de ciudad únicamente).
        return userRepositoryPort.findById(userId).map(user -> new UserLocation(user.getCity().value(), null));
    }
}
