package com.gresk.modules.artist.infrastructure.persistence.mapper.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.model.epk.EpkShareLink;
import com.gresk.modules.artist.domain.model.epk.EpkShareLinkId;
import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkShareLinkEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class EpkShareLinkEntityMapper {

    public EpkShareLink toDomain(EpkShareLinkEntity e) {
        return EpkShareLink.reconstitute(
                EpkShareLinkId.of(e.getId()),
                EpkAssetId.of(e.getEpkAssetId()),
                e.getVersionNumber(),
                PromoterId.of(e.getPromoterId()),
                e.getToken(),
                e.getExpiresAt(),
                e.getMaxDownloads(),
                e.getDownloadCount(),
                e.isRevoked(),
                e.getCreatedByUserId(),
                e.getCreatedAt()
        );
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
                .createdByUserId(link.getCreatedByUserId())
                .createdAt(link.getCreatedAt())
                .build();
    }
}
