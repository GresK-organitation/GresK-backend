package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.discovery.application.dto.UserDiscoveryView;
import com.gresk.modules.discovery.application.port.in.collection.ListMyDiscoveriesUseCase;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListMyDiscoveriesService implements ListMyDiscoveriesUseCase {

    private final UserArtistDiscoveryRepository discoveries;
    private final UserDiscoveryViews views;

    @Override
    public List<UserDiscoveryView> execute(UserId userId) {
        return views.of(userId, discoveries.findAllByUser(userId));
    }
}
