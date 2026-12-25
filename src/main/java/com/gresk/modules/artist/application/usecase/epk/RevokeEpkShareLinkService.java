package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.port.in.epk.RevokeEpkShareLinkUseCase;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RevokeEpkShareLinkService implements RevokeEpkShareLinkUseCase {

    private final OwnedEpkAssets ownedAssets;
    private final EpkShareLinkRepository links;

    @Override
    public void execute(UUID artistId, UUID shareLinkId, UUID promoterId) {
        EpkShareLink link = links.findById(EpkShareLinkId.of(shareLinkId))
                .filter(found -> found.getPromoterId().equals(PromoterId.of(promoterId)))
                .orElseThrow(EpkShareLinkNotFoundException::new);
        ownedAssets.find(artistId, link.getEpkAssetId().value(), promoterId);
        link.revoke();
        links.save(link);
    }
}
