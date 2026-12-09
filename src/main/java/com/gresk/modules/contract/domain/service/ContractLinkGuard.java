package com.gresk.modules.contract.domain.service;

import com.gresk.modules.contract.domain.port.out.BrandingRepositoryPort;
import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.port.out.ArtistRepositoryPort;
import com.gresk.modules.contract.domain.exception.ContractLinkNotOwnedException;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.modules.rider.domain.model.RiderId;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Un contrato solo puede apuntar a artistas y riders de su propia promotora. */
@Component
@RequiredArgsConstructor
public class ContractLinkGuard {

    private final ArtistRepositoryPort artistRepository;
    private final RiderRepositoryPort  riderRepository;
    private final BrandingRepositoryPort brandingRepository;

    public void requireOwnArtist(UUID artistId, UUID promoterId) {
        if (artistId != null
                && artistRepository.findByIdAndPromoterId(ArtistId.of(artistId), PromoterId.of(promoterId)).isEmpty()) {
            throw new ContractLinkNotOwnedException("artista");
        }
    }

    public void requireOwnLogo(UUID logoId, UUID promoterId) {
        if (logoId != null && brandingRepository.logo(logoId).filter(l -> l.promoterId().equals(promoterId)).isEmpty()) {
            throw new ContractLinkNotOwnedException("logo");
        }
    }

    public void requireOwnRider(UUID riderId, UUID promoterId) {
        if (riderId != null && riderRepository.findById(RiderId.of(riderId.toString()))
                .filter(r -> r.getPromoterId().equals(PromoterId.of(promoterId))).isEmpty()) {
            throw new ContractLinkNotOwnedException("rider");
        }
    }
}
