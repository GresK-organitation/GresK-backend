package com.gresk.modules.discovery.application.usecase;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.valueobject.DiscoverySource;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Quita una fuente (p. ej. "Guardar") de un descubrimiento; el descubrimiento en sí se conserva. */
@Service
@RequiredArgsConstructor
public class RemoveDiscoverySourceService {

    private final UserArtistDiscoveryRepository discoveryRepository;

    @Transactional
    public void handle(UserId userId, ArtistId artistId, DiscoverySource source) {
        discoveryRepository.findByUserAndArtist(userId, artistId).ifPresent(discovery -> {
            discovery.removeSource(source);
            discoveryRepository.save(discovery);
        });
    }
}
