package com.gresk.modules.artist.infrastructure.persistence.mapper.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkShareLinkEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class EpkShareLinkEntityMapper {

    public EpkShareLink toDomain(EpkShareLinkEntity entity) {
        return EpkShareLink.reconstitute(EpkShareLinkId.of(entity.getId()), EpkAssetId.of(entity.getEpkAssetId()),
                entity.getVersionNumber(), PromoterId.of(entity.getPromoterId()), entity.getToken(), entity.getExpiresAt(),
                entity.getMaxDownloads(), entity.getDownloadCount(), entity.isRevoked(), entity.getCreatedBy(),
                entity.getCreatedAt());
    }

    public EpkShareLinkEntity toEntity(EpkShareLink link) {
        return EpkShareLinkEntity.builder()
                .id(link.getId().value())
                .epkAssetId(link.getEpkAssetId().value())
                .versionNumber(link.getVersionNumber())
                .promoterId(link.getPromoterId().value())
                .token(link.getToken())
                .expiresAt(link.getExpiresAt())
                .maxDownloads(link.getMaxDownloads())
                .downloadCount(link.getDownloadCount())
                .revoked(link.isRevoked())
                .createdBy(link.getCreatedBy())
                .createdAt(link.getCreatedAt())
                .build();
    }
}
