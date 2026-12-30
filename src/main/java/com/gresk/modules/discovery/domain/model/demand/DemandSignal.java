package com.gresk.modules.discovery.domain.model.demand;

import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.Objects;

/**
 * El voto «quiero que vengan a mi ciudad» de una persona a un artista. Hay uno por persona y artista, y nunca se borra: se retira y se
 * puede volver a dar. Así se conserva cuándo se dio por primera vez y alternar el voto no infla la demanda.
 */
public final class DemandSignal {

    private final DemandSignalId id;
    private final ArtistId artistId;
    private final UserId userId;
    private final Instant createdAt;
    private final Instant firstRaisedAt;

    private DemandCity city;
    private DemandSource source;
    private DemandSignalStatus status;
    private Instant raisedAt;
    private Instant withdrawnAt;
    private int reactivationCount;

    private DemandSignal(DemandSignalId id, ArtistId artistId, UserId userId, DemandCity city, DemandSource source,
                          DemandSignalStatus status, Instant createdAt, Instant firstRaisedAt, Instant raisedAt, Instant withdrawnAt,
                          int reactivationCount) {
        this.id = Objects.requireNonNull(id);
        this.artistId = Objects.requireNonNull(artistId);
        this.userId = Objects.requireNonNull(userId);
        this.city = Objects.requireNonNull(city);
        this.source = Objects.requireNonNull(source);
        this.status = Objects.requireNonNull(status);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.firstRaisedAt = Objects.requireNonNull(firstRaisedAt);
        this.raisedAt = Objects.requireNonNull(raisedAt);
        this.withdrawnAt = withdrawnAt;
        this.reactivationCount = reactivationCount;
    }

    public static DemandSignal raise(ArtistId artistId, UserId userId, DemandCity city, DemandSource source) {
        Instant now = Instant.now();
        return new DemandSignal(DemandSignalId.generate(), artistId, userId, city, source,
                DemandSignalStatus.ACTIVE, now, now, now, null, 0);
    }

    public static DemandSignal reconstitute(DemandSignalId id, ArtistId artistId, UserId userId, DemandCity city,
                                             DemandSource source, DemandSignalStatus status, Instant createdAt,
                                             Instant firstRaisedAt, Instant raisedAt, Instant withdrawnAt,
                                             int reactivationCount) {
        return new DemandSignal(id, artistId, userId, city, source, status, createdAt, firstRaisedAt, raisedAt,
                withdrawnAt, reactivationCount);
    }

    /** @return {@code false} si ya estaba retirado */
    public boolean withdraw() {
        if (!isActive()) return false;
        status = DemandSignalStatus.WITHDRAWN;
        withdrawnAt = Instant.now();
        return true;
    }

    /**
     * Vuelve a dar un voto retirado, ahora para la ciudad actual.
     *
     * @return {@code false} si seguía activo, y entonces no cambia nada
     */
    public boolean raiseAgain(DemandCity city, DemandSource source) {
        if (isActive()) return false;
        this.status = DemandSignalStatus.ACTIVE;
        this.city = Objects.requireNonNull(city);
        this.source = Objects.requireNonNull(source);
        this.reactivationCount++;
        this.raisedAt = Instant.now();
        this.withdrawnAt = null;
        return true;
    }

    public boolean isActive() {
        return status == DemandSignalStatus.ACTIVE;
    }

    public DemandSignalId getId() { return id; }
    public ArtistId getArtistId() { return artistId; }
    public UserId getUserId() { return userId; }
    public DemandCity getCity() { return city; }
    public DemandSource getSource() { return source; }
    public DemandSignalStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getFirstRaisedAt() { return firstRaisedAt; }
    /** Cuándo se dio por última vez, aunque después se haya retirado. */
    public Instant getRaisedAt() { return raisedAt; }
    public Instant getWithdrawnAt() { return withdrawnAt; }
    public int getReactivationCount() { return reactivationCount; }
}
