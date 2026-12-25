package com.gresk.modules.artist.infrastructure.persistence.mapper.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAsset;
import com.gresk.modules.artist.domain.model.epk.EpkAssetId;
import com.gresk.modules.artist.domain.model.epk.EpkAssetVersion;
import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkAssetEntity;
import com.gresk.modules.artist.infrastructure.persistence.entity.epk.EpkAssetVersionEmbeddable;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class EpkAssetEntityMapper {

    public EpkAsset toDomain(EpkAssetEntity entity) {
        return EpkAsset.reconstitute(EpkAssetId.of(entity.getId()), ArtistId.of(entity.getArtistId()),
                PromoterId.of(entity.getPromoterId()), entity.getType(), entity.getLabel(),
                entity.getVersions().stream().map(EpkAssetEntityMapper::toDomain).toList(), entity.isArchived(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public EpkAssetEntity toEntity(EpkAsset asset) {
        return EpkAssetEntity.builder()
                .id(asset.getId().value())
                .artistId(asset.getArtistId().value())
                .promoterId(asset.getPromoterId().value())
                .type(asset.getType())
                .label(asset.getLabel())
                .archived(asset.isArchived())
                .versions(asset.getVersions().stream().map(EpkAssetEntityMapper::toEmbeddable)
                        .collect(Collectors.toCollection(ArrayList::new)))
                .createdAt(asset.getCreatedAt())
                .updatedAt(asset.getUpdatedAt())
                .build();
    }

    private static EpkAssetVersion toDomain(EpkAssetVersionEmbeddable version) {
        return new EpkAssetVersion(version.getVersionNumber(), AssetId.reconstitute(version.getStoredFile()), version.getFileName(),
                version.getMimeType(), version.getFileSizeBytes(), version.getUploadedBy(), version.getUploadedAt());
    }

    private static EpkAssetVersionEmbeddable toEmbeddable(EpkAssetVersion version) {
        return EpkAssetVersionEmbeddable.builder()
                .versionNumber(version.versionNumber())
                .storedFile(version.storedFile().value())
                .fileName(version.fileName())
                .mimeType(version.mimeType())
                .fileSizeBytes(version.fileSizeBytes())
                .uploadedBy(version.uploadedBy())
                .uploadedAt(version.uploadedAt())
                .build();
    }
}
