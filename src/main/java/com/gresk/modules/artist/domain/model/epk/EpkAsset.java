package com.gresk.modules.artist.domain.model.epk;

import com.gresk.modules.artist.domain.exception.epk.EpkAssetArchivedException;
import com.gresk.modules.artist.domain.exception.epk.EpkAssetVersionNotFoundException;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Un material del EPK de un artista (dosier, logo, foto de prensa o rider) con todas sus versiones. Las versiones van numeradas
 * desde 1 sin huecos, y a un material archivado no se le pueden añadir más.
 */
public final class EpkAsset {

    private final EpkAssetId            id;
    private final ArtistId              artistId;
    private final PromoterId            promoterId;
    private final EpkAssetType          type;
    private final String                label;
    private final List<EpkAssetVersion> versions;
    private final Instant               createdAt;

    private boolean                     archived;
    private Instant                     updatedAt;

    private EpkAsset(EpkAssetId id, ArtistId artistId, PromoterId promoterId, EpkAssetType type, String label,
                     List<EpkAssetVersion> versions, boolean archived, Instant createdAt, Instant updatedAt) {
        this.id         = Objects.requireNonNull(id);
        this.artistId   = Objects.requireNonNull(artistId);
        this.promoterId = Objects.requireNonNull(promoterId);
        this.type       = Objects.requireNonNull(type);
        this.label      = Objects.requireNonNull(label);
        this.versions   = new ArrayList<>(versions);
        this.archived   = archived;
        this.createdAt  = Objects.requireNonNull(createdAt);
        this.updatedAt  = Objects.requireNonNull(updatedAt);
    }

    /** Material nuevo con su primera versión. */
    public static EpkAsset create(ArtistId artistId, PromoterId promoterId, EpkAssetType type, String label, AssetId storedFile,
                                  String fileName, String mimeType, long fileSizeBytes, String uploadedBy) {
        Instant now = Instant.now();
        return new EpkAsset(EpkAssetId.generate(), artistId, promoterId, type, label.trim(),
                List.of(new EpkAssetVersion(1, storedFile, fileName, mimeType, fileSizeBytes, uploadedBy, now)), false, now, now);
    }

    public static EpkAsset reconstitute(EpkAssetId id, ArtistId artistId, PromoterId promoterId, EpkAssetType type, String label,
                                        List<EpkAssetVersion> versions, boolean archived, Instant createdAt, Instant updatedAt) {
        return new EpkAsset(id, artistId, promoterId, type, label, versions, archived, createdAt, updatedAt);
    }

    public void addVersion(AssetId storedFile, String fileName, String mimeType, long fileSizeBytes, String uploadedBy) {
        requireNotArchived();
        updatedAt = Instant.now();
        versions.add(new EpkAssetVersion(currentVersion().versionNumber() + 1, storedFile, fileName, mimeType, fileSizeBytes,
                uploadedBy, updatedAt));
    }

    public void requireNotArchived() {
        if (archived) throw new EpkAssetArchivedException(id);
    }

    public EpkAssetVersion currentVersion() {
        return versions.getLast();
    }

    public EpkAssetVersion findVersion(int versionNumber) {
        return versions.stream().filter(version -> version.versionNumber() == versionNumber).findFirst()
                .orElseThrow(() -> new EpkAssetVersionNotFoundException(id, versionNumber));
    }

    public void archive() {
        archived = true;
        updatedAt = Instant.now();
    }

    public EpkAssetId            getId()         { return id; }
    public ArtistId              getArtistId()   { return artistId; }
    public PromoterId            getPromoterId() { return promoterId; }
    public EpkAssetType          getType()       { return type; }
    public String                getLabel()      { return label; }
    public List<EpkAssetVersion> getVersions()   { return List.copyOf(versions); }
    public boolean               isArchived()    { return archived; }
    public Instant               getCreatedAt()  { return createdAt; }
    public Instant               getUpdatedAt()  { return updatedAt; }
}
