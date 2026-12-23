package com.gresk.modules.contract.domain.service;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.contract.domain.exception.ContractLinkNotOwnedException;
import com.gresk.modules.contract.domain.port.out.BrandingRepositoryPort;
import com.gresk.modules.rider.api.RiderApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Un contrato solo puede apuntar a artistas y riders de su propia promotora. */
@Component
@RequiredArgsConstructor
public class ContractLinkGuard {

    private final ArtistApi artists;
    private final RiderApi riders;
    private final BrandingRepositoryPort brandingRepository;

    public void requireOwnArtist(UUID artistId, UUID promoterId) {
        if (artistId != null && !artists.isOwnedBy(artistId, promoterId)) {
            throw new ContractLinkNotOwnedException("artista");
        }
    }

    public void requireOwnLogo(UUID logoId, UUID promoterId) {
        if (logoId != null && brandingRepository.logo(logoId).filter(l -> l.promoterId().equals(promoterId)).isEmpty()) {
            throw new ContractLinkNotOwnedException("logo");
        }
    }

    public void requireOwnRider(UUID riderId, UUID promoterId) {
        if (riderId != null && !riders.isOwnedBy(riderId, promoterId)) {
            throw new ContractLinkNotOwnedException("rider");
        }
    }
}
