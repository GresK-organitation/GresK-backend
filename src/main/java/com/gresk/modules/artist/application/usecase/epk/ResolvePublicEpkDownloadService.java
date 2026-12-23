package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.dto.epk.ResolvedEpkDownload;
import com.gresk.modules.artist.application.port.in.epk.ResolvePublicEpkDownloadUseCase;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetVersion;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ResolvePublicEpkDownloadService implements ResolvePublicEpkDownloadUseCase {

    private final EpkShareLinkRepository shareLinkRepository;
    private final EpkAssetRepository     epkAssetRepository;
    private final RawFileStoragePort         rawFileStorage;

    @Override
    public ResolvedEpkDownload execute(String token) {
        // El token ES la autorización: sin promoterId, endpoint público.
        EpkShareLink link = shareLinkRepository.findByToken(token)
                .orElseThrow(() -> new EpkShareLinkNotFoundException(token));

        link.registerDownload(); // valida revoked/expired/maxDownloads, lanza si no usable
        shareLinkRepository.save(link);

        EpkAsset asset = epkAssetRepository.findById(link.getEpkAssetId())
                .orElseThrow(() -> new EpkAssetNotFoundException(link.getEpkAssetId().toString()));
        EpkAssetVersion version = asset.findVersion(link.getVersionNumber());

        String url = rawFileStorage.resolveUrl(version.storedFile());
        return new ResolvedEpkDownload(url, version.fileName());
    }
}
