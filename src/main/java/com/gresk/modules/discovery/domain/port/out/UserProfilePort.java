package com.gresk.modules.discovery.domain.port.out;

import com.gresk.shared.domain.id.UserId;

import java.util.Optional;

/** Lookup de solo lectura al módulo `user`, para resolver la ubicación del usuario. */
public interface UserProfilePort {
    Optional<String> findCityByUserId(UserId userId);

    Optional<UserLocation> findLocationByUserId(UserId userId);
}
