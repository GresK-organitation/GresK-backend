package com.gresk.modules.discovery.application.usecase;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.exception.ArtistDiscoveryProfileNotFoundException;
import com.gresk.modules.discovery.domain.exception.DailyDiscoveryCapExceededException;
import com.gresk.modules.discovery.domain.model.ArtistDiscoveryProfile;
import com.gresk.modules.discovery.domain.model.SizeTier;
import com.gresk.modules.discovery.domain.model.UserArtistDiscovery;
import com.gresk.modules.discovery.domain.model.valueobject.DiscoverySource;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogPort;
import com.gresk.modules.discovery.domain.port.out.ArtistDiscoveryProfileRepository;
import com.gresk.modules.discovery.domain.port.out.UserArtistDiscoveryRepository;
import com.gresk.modules.user.domain.model.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Registra el descubrimiento de un artista en "El Descenso". Idempotente por
 * (usuario, artista): la primera llamada congela el tier actual del artista
 * (nunca el que diga el cliente); las siguientes solo añaden la fuente.
 */
@Service
@RequiredArgsConstructor
public class RegisterDiscoveryService {

    static final int DAILY_NEW_DISCOVERY_CAP = 50;

    private final UserArtistDiscoveryRepository discoveryRepository;
    private final ArtistDiscoveryProfileRepository profileRepository;
    private final ArtistCatalogPort artistCatalogPort;

    /** @return {@code true} si se ha creado un descubrimiento nuevo. */
    @Transactional
    public boolean handle(UserId userId, ArtistId artistId, DiscoverySource source) {
        var existing = discoveryRepository.findByUserAndArtist(userId, artistId);
        if (existing.isPresent()) {
            UserArtistDiscovery discovery = existing.get();
            discovery.addSource(source);
            discoveryRepository.save(discovery);
            return false;
        }

        artistCatalogPort.findById(artistId)
                .orElseThrow(() -> new ArtistDiscoveryProfileNotFoundException("Artist not found in catalog: " + artistId));

        long createdToday = discoveryRepository.countCreatedByUserSince(userId, Instant.now().minus(24, ChronoUnit.HOURS));
        if (createdToday >= DAILY_NEW_DISCOVERY_CAP) {
            throw new DailyDiscoveryCapExceededException(userId, DAILY_NEW_DISCOVERY_CAP);
        }

        SizeTier tier = profileRepository.findByArtistId(artistId)
                .map(ArtistDiscoveryProfile::getSizeTier)
                .orElse(SizeTier.NO_SPOTIFY);
        discoveryRepository.save(UserArtistDiscovery.create(userId, artistId, tier, source));
        return true;
    }
}
