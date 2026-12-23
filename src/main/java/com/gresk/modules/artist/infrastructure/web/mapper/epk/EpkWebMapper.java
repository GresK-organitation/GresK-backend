package com.gresk.modules.artist.infrastructure.web.mapper.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetVersion;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.infrastructure.web.dto.epk.EpkAssetResponse;
import com.gresk.modules.artist.infrastructure.web.dto.epk.EpkAssetVersionResponse;
import com.gresk.modules.artist.infrastructure.web.dto.epk.EpkShareLinkResponse;
import com.gresk.shared.domain.port.out.RawFileStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EpkWebMapper {

    private final RawFileStoragePort storage;

    public EpkAssetResponse toResponse(EpkAsset asset) {
        return new EpkAssetResponse(asset.getId().value(), asset.getArtistId().value(), asset.getPromoterId().value(),
                asset.getType(), asset.getLabel(), asset.isArchived(), asset.getVersions().stream().map(this::toResponse).toList(),
                asset.getCreatedAt(), asset.getUpdatedAt());
    }

    public EpkShareLinkResponse toResponse(EpkShareLink link) {
        return new EpkShareLinkResponse(link.getId().value(), link.getEpkAssetId().value(), link.getVersionNumber(), link.getToken(),
                "/api/v1/public/epk/" + link.getToken(), link.getExpiresAt(), link.getMaxDownloads(), link.getDownloadCount(),
                link.isRevoked(), link.getCreatedAt());
    }

    private EpkAssetVersionResponse toResponse(EpkAssetVersion version) {
        return new EpkAssetVersionResponse(version.versionNumber(), storage.resolveUrl(version.storedFile()), version.fileName(),
                version.mimeType(), version.fileSizeBytes(), version.uploadedBy(), version.uploadedAt());
    }
}
