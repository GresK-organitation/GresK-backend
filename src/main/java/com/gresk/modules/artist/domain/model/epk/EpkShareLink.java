package com.gresk.modules.artist.domain.model.epk;

import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkExpiredException;
import com.gresk.modules.artist.domain.exception.epk.EpkShareLinkRevokedException;
import com.gresk.shared.domain.id.PromoterId;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Enlace público y temporal para descargar una versión concreta de un material del EPK. Caduca siempre, se puede retirar antes y
 * puede tener un máximo de descargas.
 */
public final class EpkShareLink {

    private final EpkShareLinkId id;
    private final EpkAssetId     epkAssetId;
    private final int            versionNumber;
    private final PromoterId     promoterId;
    private final String         token;
    private final Instant        expiresAt;
    private final Integer        maxDownloads;    // null si no tiene límite
    private final String         createdBy;
    private final Instant        createdAt;

    private int                  downloadCount;
    private boolean              revoked;

    private EpkShareLink(EpkShareLinkId id, EpkAssetId epkAssetId, int versionNumber, PromoterId promoterId, String token,
                         Instant expiresAt, Integer maxDownloads, int downloadCount, boolean revoked, String createdBy,
                         Instant createdAt) {
        this.id            = Objects.requireNonNull(id);
        this.epkAssetId    = Objects.requireNonNull(epkAssetId);
        this.versionNumber = versionNumber;
        this.promoterId    = Objects.requireNonNull(promoterId);
        this.token         = Objects.requireNonNull(token);
        this.expiresAt     = Objects.requireNonNull(expiresAt);
        this.maxDownloads  = maxDownloads;
        this.downloadCount = downloadCount;
        this.revoked       = revoked;
        this.createdBy     = createdBy;
        this.createdAt     = Objects.requireNonNull(createdAt);
    }

    /** @param maxDownloads {@code null} para no poner límite */
    public static EpkShareLink issue(EpkAssetId epkAssetId, int versionNumber, PromoterId promoterId, Duration validFor,
                                     Integer maxDownloads, String createdBy) {
        Instant now = Instant.now();
        String token = UUID.randomUUID().toString().replace("-", "");
        return new EpkShareLink(EpkShareLinkId.generate(), epkAssetId, versionNumber, promoterId, token, now.plus(validFor),
                maxDownloads, 0, false, createdBy, now);
    }

    public static EpkShareLink reconstitute(EpkShareLinkId id, EpkAssetId epkAssetId, int versionNumber, PromoterId promoterId,
                                            String token, Instant expiresAt, Integer maxDownloads, int downloadCount,
                                            boolean revoked, String createdBy, Instant createdAt) {
        return new EpkShareLink(id, epkAssetId, versionNumber, promoterId, token, expiresAt, maxDownloads, downloadCount, revoked,
                createdBy, createdAt);
    }

    /** Cuenta una descarga. Falla con 410 si el enlace se ha retirado, ha caducado o ya no le quedan descargas. */
    public void registerDownload(Instant now) {
        if (revoked) throw new EpkShareLinkRevokedException(id);
        boolean usedUp = maxDownloads != null && downloadCount >= maxDownloads;
        if (now.isAfter(expiresAt) || usedUp) throw new EpkShareLinkExpiredException(id);
        downloadCount++;
    }

    public void revoke() {
        revoked = true;
    }

    public EpkShareLinkId getId()            { return id; }
    public EpkAssetId     getEpkAssetId()    { return epkAssetId; }
    public int            getVersionNumber() { return versionNumber; }
    public PromoterId     getPromoterId()    { return promoterId; }
    public String         getToken()         { return token; }
    public Instant        getExpiresAt()     { return expiresAt; }
    public Integer        getMaxDownloads()  { return maxDownloads; }
    public int            getDownloadCount() { return downloadCount; }
    public boolean        isRevoked()        { return revoked; }
    public String         getCreatedBy()     { return createdBy; }
    public Instant        getCreatedAt()     { return createdAt; }
}
