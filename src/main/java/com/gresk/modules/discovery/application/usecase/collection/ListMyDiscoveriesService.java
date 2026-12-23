package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.application.port.in.collection.ListMyDiscoveriesUseCase;
import com.gresk.modules.discovery.domain.model.collection.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListMyDiscoveriesService implements ListMyDiscoveriesUseCase {

    private final UserArtistDiscoveryRepository discoveries;
    private final UserDiscoveryViews views;

    @Override
    public PageResult<UserDiscoveryView> execute(UserId userId, PageQuery page) {
        PageResult<UserArtistDiscovery> found = discoveries.findByUser(userId, page);
        return new PageResult<>(views.of(userId, found.content()), page, found.total());
    }
}
