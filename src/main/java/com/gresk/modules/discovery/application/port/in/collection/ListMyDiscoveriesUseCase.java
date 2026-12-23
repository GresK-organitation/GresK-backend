package com.gresk.modules.discovery.application.port.in.collection;

import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.shared.domain.id.UserId;

import java.util.List;

/** Los artistas que ha descubierto una persona, los últimos primero. */
public interface ListMyDiscoveriesUseCase {

    List<UserDiscoveryView> execute(UserId userId);
}
