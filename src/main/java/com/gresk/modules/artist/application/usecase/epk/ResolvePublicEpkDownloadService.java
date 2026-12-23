package com.gresk.modules.artist.application.usecase.epk;

import com.gresk.modules.artist.application.port.in.epk.ResolvePublicEpkDownloadUseCase;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetNotFoundException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkNotFoundException;
import com.gresk.modules.artist.domain.model.epk.EpkAssetVersion;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.port.out.epk.EpkAssetRepository;
import com.gresk.modules.artist.domain.port.out.epk.EpkShareLinkRepository;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class ResolvePublicEpkDownloadService implements ResolvePublicEpkDownloadUseCase {

    private final EpkShareLinkRepository links;
    private final EpkAssetRepository assets;
    private final RawFileStoragePort storage;

    @Override
    public String execute(String token) {
        EpkShareLink link = links.findByTokenForUpdate(token).orElseThrow(EpkShareLinkNotFoundException::new);
        link.registerDownload(Instant.now());
        links.save(link);
        EpkAssetVersion version = assets.findById(link.getEpkAssetId())
                .orElseThrow(() -> new EpkAssetNotFoundException(link.getEpkAssetId()))
                .findVersion(link.getVersionNumber());
        return storage.resolveUrl(version.storedFile());
    }
}
