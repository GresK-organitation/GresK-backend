package com.gresk.modules.rider.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.contract.api.PromoterBrandingApi;
import com.gresk.modules.rider.application.dto.RiderPdf;
import com.gresk.modules.rider.application.port.in.GenerateRiderPdfUseCase;
import com.gresk.modules.rider.domain.model.Rider;
import com.gresk.modules.rider.domain.port.out.RiderPdfRendererPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Sin transacción: el PDF se pinta con los datos ya leídos. */
@Service
@RequiredArgsConstructor
public class GenerateRiderPdfService implements GenerateRiderPdfUseCase {

    private final OwnedRiders ownedRiders;
    private final ArtistApi artists;
    private final PromoterBrandingApi brandings;
    private final RiderPdfRendererPort renderer;

    @Override
    public RiderPdf execute(UUID riderId, UUID promoterId) {
        Rider rider = ownedRiders.find(riderId, promoterId);
        String artistName = artists.find(rider.getArtistId().value()).map(ArtistView::name).orElse(null);
        return new RiderPdf(rider, renderer.render(rider, artistName, brandings.findLogo(promoterId).orElse(null)));
    }
}
