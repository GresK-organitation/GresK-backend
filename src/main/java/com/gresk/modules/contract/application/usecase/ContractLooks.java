package com.gresk.modules.contract.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.artist.api.ArtistView;
import com.gresk.modules.contract.application.dto.ContractWithLook;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.Logo;
import com.gresk.modules.contract.domain.model.valueobject.LogoPosition;
import com.gresk.modules.contract.domain.port.out.LogoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Reúne lo que hace falta para enseñar un contrato: el logo y el nombre del artista. */
@Component
@RequiredArgsConstructor
class ContractLooks {

    private final LogoRepository logos;
    private final ArtistApi artists;

    ContractWithLook of(Contract contract) {
        UUID artistId = contract.getLinks().artistId();
        String artistName = artistId == null ? null : artists.find(artistId).map(ArtistView::name).orElse(null);
        return new ContractWithLook(contract, artistName, logo(contract.getLayout()));
    }

    private Logo logo(ContractLayout layout) {
        boolean hidden = layout == null || layout.logoId() == null || layout.logoPosition() == LogoPosition.NONE;
        return hidden ? null : logos.findById(layout.logoId()).orElse(null);
    }
}
