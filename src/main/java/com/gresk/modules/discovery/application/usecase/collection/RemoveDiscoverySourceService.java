package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.discovery.application.port.in.collection.RemoveDiscoverySourceUseCase;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import com.gresk.shared.domain.port.out.UserTurnPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class RemoveDiscoverySourceService implements RemoveDiscoverySourceUseCase {

    private final UserTurnPort turn;
    private final UserArtistDiscoveryRepository discoveries;

    @Override
    public void execute(UserId userId, ArtistId artistId, DiscoverySource source) {
        turn.take("discovery", userId);
        discoveries.find(userId, artistId).ifPresent(discovery -> {
            discovery.removeSource(source);
            discoveries.save(discovery);
        });
    }
}
