package com.gresk.modules.artist.infrastructure.persistence.entity.epk;

import com.gresk.modules.artist.domain.model.epk.EpkAssetType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "epk_asset")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EpkAssetEntity {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false, updatable = false)
    private UUID artistId;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EpkAssetType type;

    @Column(nullable = false, length = 150)
    private String label;

    @Column(nullable = false)
    private boolean archived;

    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "epk_asset_version", joinColumns = @JoinColumn(name = "epk_asset_id"))
    @OrderBy("versionNumber")
    @Builder.Default
    private List<EpkAssetVersionEmbeddable> versions = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    public void update(EpkAssetEntity changed) {
        archived = changed.archived;
        updatedAt = changed.updatedAt;
        // Las versiones no se modifican ni se borran: solo se añaden al final.
        versions.addAll(changed.versions.subList(versions.size(), changed.versions.size()));
    }
}
