package com.gresk.modules.discovery.application.port.in.collection;

import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;

/** Los artistas que ha descubierto una persona, los últimos primero. */
public interface ListMyDiscoveriesUseCase {

    PageResult<UserDiscoveryView> execute(UserId userId, PageQuery page);
}
