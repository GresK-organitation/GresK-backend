package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.command.epk.GenerateEpkShareLinkCommand;
import com.gresk.modules.artist.application.port.in.epk.GenerateEpkShareLinkUseCase;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Transactional
public class GenerateEpkShareLinkService implements GenerateEpkShareLinkUseCase {

    private final EpkAssetRepository     epkAssetRepository;
    private final EpkShareLinkRepository shareLinkRepository;

    @Override
    public EpkShareLink execute(GenerateEpkShareLinkCommand command) {
        PromoterId promoterId = PromoterId.of(command.promoterId());
        EpkAssetId epkAssetId = EpkAssetId.of(command.epkAssetId());

        EpkAsset asset = epkAssetRepository.findByIdAndPromoterId(epkAssetId, promoterId)
                .orElseThrow(() -> new EpkAssetNotFoundException(command.epkAssetId()));

        int versionNumber = command.versionNumber() != null
                ? command.versionNumber()
                : asset.currentVersion().versionNumber();

        EpkShareLink link = EpkShareLink.issue(
                epkAssetId, versionNumber, promoterId,
                Duration.ofHours(command.expiresInHours()),
                command.maxDownloads(),
                command.createdByUserId()
        );
        return shareLinkRepository.save(link);
    }
}
