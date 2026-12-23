package com.gresk.modules.discovery.application.usecase.profile;

import com.gresk.modules.discovery.application.port.in.profile.RecalculateAllDiscoveryProfilesUseCase;
import com.gresk.modules.discovery.domain.port.out.ArtistCatalogPort;
import com.gresk.shared.domain.id.ArtistId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Recalcula el perfil de descubrimiento de todos los artistas del catálogo.
 * Un fallo aislado no bloquea el resto del batch — mismo criterio que
 * RecalculateStaleMusicDnaUseCase.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecalculateAllDiscoveryProfilesService implements RecalculateAllDiscoveryProfilesUseCase {

    private final ArtistCatalogPort artistCatalogPort;
    private final RecalculateArtistDiscoveryProfileService recalculateArtistDiscoveryProfileUseCase;

    @Override
    public void execute() {
        for (ArtistId artistId : artistCatalogPort.findAllArtistIds()) {
            try {
                recalculateArtistDiscoveryProfileUseCase.execute(artistId);
            } catch (Exception e) {
                log.error("Failed to recalculate discovery profile for artist {}: {}", artistId, e.getMessage());
            }
        }
    }
}
