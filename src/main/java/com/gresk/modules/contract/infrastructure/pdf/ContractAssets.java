package com.gresk.modules.contract.infrastructure.pdf;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.artist.domain.port.out.ArtistRepositoryPort;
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
    private final ArtistRepositoryPort   artists;

    public record Assets(String artistName, Logo logo) {}

    public Assets forContract(Contract contract) {
        String artist = contract.getLinkedArtistId() == null ? null
                : artists.findById(ArtistId.of(contract.getLinkedArtistId()))
                        .map(a -> a.getName() == null ? null : a.getName().value()).orElse(null);
        var layout = contract.getLayout();
        Logo logo = layout == null || layout.logoId() == null || "NONE".equals(layout.logoPosition()) ? null
                : brandings.logo(layout.logoId()).orElse(null);
        return new Assets(artist, logo);
    }
}
