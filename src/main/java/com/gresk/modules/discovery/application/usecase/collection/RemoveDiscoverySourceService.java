package com.gresk.modules.discovery.application.usecase.collection;

import com.gresk.modules.discovery.application.port.in.collection.RemoveDiscoverySourceUseCase;
import com.gresk.modules.discovery.domain.model.collection.DiscoverySource;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Quita una fuente (p. ej. "Guardar") de un descubrimiento; el descubrimiento en sí se conserva. */
@Service
@RequiredArgsConstructor
public class RemoveDiscoverySourceService implements RemoveDiscoverySourceUseCase {

    private final UserArtistDiscoveryRepository discoveryRepository;

    @Transactional
    @Override
    public void execute(UserId userId, ArtistId artistId, DiscoverySource source) {
        discoveryRepository.findByUserAndArtist(userId, artistId).ifPresent(discovery -> {
            discovery.removeSource(source);
            discoveryRepository.save(discovery);
        });
    }
}
