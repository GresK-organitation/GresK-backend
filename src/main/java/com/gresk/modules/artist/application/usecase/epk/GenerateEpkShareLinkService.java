package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.command.epk.GenerateEpkShareLinkCommand;
import com.gresk.modules.artist.application.port.in.epk.GenerateEpkShareLinkUseCase;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetVersion;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GenerateEpkShareLinkService implements GenerateEpkShareLinkUseCase {

    private final OwnedEpkAssets ownedAssets;
    private final EpkShareLinkRepository links;

    @Override
    public EpkShareLink execute(GenerateEpkShareLinkCommand command) {
        EpkAsset asset = ownedAssets.find(command.artistId(), command.epkAssetId(), command.promoterId());
        EpkAssetVersion version = command.versionNumber() == null ? asset.currentVersion() : asset.findVersion(command.versionNumber());
        return links.save(EpkShareLink.issue(asset.getId(), version.versionNumber(), asset.getPromoterId(), command.validFor(),
                command.maxDownloads(), command.promoterId().toString()));
    }
}
