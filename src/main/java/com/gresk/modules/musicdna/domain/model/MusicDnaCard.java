package com.gresk.modules.musicdna.domain.model;

import com.gresk.modules.user.domain.model.UserId;
import com.gresk.shared.domain.valueobject.AssetId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Carta exportable de un {@link UserMusicDna}: una imagen generada a partir
 * de un snapshot concreto (nunca "en vivo"), accesible públicamente vía
 * {@link #shareToken()} — opaco, no derivable del {@code userId}, para que
 * la carta se pueda compartir fuera de la app sin filtrar el usuario real.
 */
public final class MusicDnaCard {

    private final MusicDnaCardId id;
    private final UserId         userId;
    private final String         shareToken;
    private final AssetId        imageAssetId;
    private final String         summaryPhrase;
    private final Instant        sourceDnaCalculatedAt;
    private final Instant        createdAt;

    private MusicDnaCard(MusicDnaCardId id, UserId userId, String shareToken, AssetId imageAssetId,
                          String summaryPhrase, Instant sourceDnaCalculatedAt, Instant createdAt) {
        this.id                    = Objects.requireNonNull(id);
        this.userId                = Objects.requireNonNull(userId);
        this.shareToken            = Objects.requireNonNull(shareToken);
        this.imageAssetId          = Objects.requireNonNull(imageAssetId);
        this.summaryPhrase         = Objects.requireNonNull(summaryPhrase);
        this.sourceDnaCalculatedAt = Objects.requireNonNull(sourceDnaCalculatedAt);
        this.createdAt             = Objects.requireNonNull(createdAt);
    }

    public static MusicDnaCard issue(UserId userId, AssetId imageAssetId, UserMusicDna sourceDna) {
        String opaqueToken = UUID.randomUUID().toString().replace("-", "");
        return new MusicDnaCard(MusicDnaCardId.generate(), userId, opaqueToken,
                imageAssetId, sourceDna.getSummaryPhrase(), sourceDna.getCalculatedAt(), Instant.now());
    }

    public static MusicDnaCard reconstitute(MusicDnaCardId id, UserId userId, String shareToken, AssetId imageAssetId,
                                             String summaryPhrase, Instant sourceDnaCalculatedAt, Instant createdAt) {
        return new MusicDnaCard(id, userId, shareToken, imageAssetId, summaryPhrase, sourceDnaCalculatedAt, createdAt);
    }

    public boolean isCurrentFor(UserMusicDna dna) {
        return sourceDnaCalculatedAt.equals(dna.getCalculatedAt());
    }

    public MusicDnaCardId id()                    { return id; }
    public UserId         userId()                { return userId; }
    public String         shareToken()            { return shareToken; }
    public AssetId        imageAssetId()          { return imageAssetId; }
    public String         summaryPhrase()         { return summaryPhrase; }
    public Instant        sourceDnaCalculatedAt() { return sourceDnaCalculatedAt; }
    public Instant        createdAt()             { return createdAt; }
}
