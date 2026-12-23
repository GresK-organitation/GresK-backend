package com.gresk.modules.contract.infrastructure.pdf;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.port.out.BrandingRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Lo que hace falta además del propio contrato para mostrarlo: el logo y el nombre del artista. */
@Component
@RequiredArgsConstructor
public class ContractAssets {

    private final BrandingRepositoryPort brandings;
    private final ArtistApi artists;

    public record Assets(String artistName, Logo logo) {}

    public Assets forContract(Contract contract) {
        String artist = contract.getLinkedArtistId() == null ? null
                : artists.find(contract.getLinkedArtistId()).map(ArtistView::name).orElse(null);
        var layout = contract.getLayout();
        Logo logo = layout == null || layout.logoId() == null || "NONE".equals(layout.logoPosition()) ? null
                : brandings.logo(layout.logoId()).orElse(null);
        return new Assets(artist, logo);
    }
}
