package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.domain.model.profile.Artist;
import com.gresk.modules.artist.domain.port.out.profile.ArtistRepository;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.BrandingRepositoryPort;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.modules.rider.domain.exception.RiderNotOwnedException;
import com.gresk.modules.rider.domain.exception.RiderNotFoundException;
import com.gresk.shared.domain.id.RiderId;
import com.gresk.modules.rider.domain.model.TechnicalRider;
import com.gresk.modules.rider.domain.port.out.RiderRepositoryPort;
import com.gresk.modules.rider.infrastructure.pdf.RiderPdfGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GenerateRiderPdfUseCase {

    private final RiderRepositoryPort riderRepository;
    private final ArtistRepository artistRepository;
    private final RiderPdfGenerator   pdfGenerator;
    private final BrandingRepositoryPort brandings;

    @Transactional(readOnly = true)
    public byte[] execute(String riderId, String promoterId) {
        TechnicalRider rider = riderRepository.findById(RiderId.of(riderId))
                .orElseThrow(() -> new RiderNotFoundException(riderId));
        if (!rider.getPromoterId().equals(PromoterId.of(promoterId))) {
            throw new RiderNotOwnedException(riderId);
        }

        String artistName = artistRepository.findById(rider.getArtistId())
                .map(Artist::getName)
                .map(name -> name.value())
                .orElse(null);

        var branding = brandings.branding(rider.getPromoterId());
        byte[] logo = branding.logoId() == null ? null
                : brandings.logo(branding.logoId()).map(Logo::content).orElse(null);
        return pdfGenerator.generate(rider, artistName, logo);
    }
}
