package com.gresk.modules.discovery.domain.model;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.valueobject.DemandCity;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSignalStatus;
import com.gresk.modules.discovery.domain.model.valueobject.DemandSource;
import com.gresk.modules.user.domain.model.UserId;

import java.time.Instant;
import java.util.Objects;

/**
 * Señal de demanda ("Bring Them"): "quiero que vengan a mi ciudad". Un
 * usuario solo puede tener una señal por artista, pero a diferencia de un
 * simple toggle crear/borrar, la fila nunca se elimina — se retira
 * ({@link #withdraw()}) y puede reactivarse ({@link #reactivate}) más
 * adelante. Esto conserva el historial necesario para el heatmap geográfico
 * y el pipeline B2B de leads para promotores, y evita que alternar el voto
 * infle artificialmente el "momentum" de un artista.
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
    private Instant withdrawnAt;
    private int reactivationCount;

    private DemandSignal(DemandSignalId id, ArtistId artistId, UserId userId, DemandCity city, DemandSource source,
                          DemandSignalStatus status, Instant createdAt, Instant firstRaisedAt, Instant withdrawnAt,
                          int reactivationCount) {
        this.id = Objects.requireNonNull(id, "DemandSignalId is required");
        this.artistId = Objects.requireNonNull(artistId, "ArtistId is required");
        this.userId = Objects.requireNonNull(userId, "UserId is required");
        this.city = Objects.requireNonNull(city, "city is required");
        this.source = Objects.requireNonNull(source, "source is required");
        this.status = Objects.requireNonNull(status, "status is required");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
        this.firstRaisedAt = Objects.requireNonNull(firstRaisedAt, "firstRaisedAt is required");
        this.withdrawnAt = withdrawnAt;
        this.reactivationCount = reactivationCount;
    }

    public static DemandSignal create(ArtistId artistId, UserId userId, DemandCity city, DemandSource source) {
        Objects.requireNonNull(city, "city is required to raise a demand signal");
        Instant now = Instant.now();
        return new DemandSignal(DemandSignalId.generate(), artistId, userId, city, source,
                DemandSignalStatus.ACTIVE, now, now, null, 0);
    }

    public static DemandSignal reconstitute(DemandSignalId id, ArtistId artistId, UserId userId, DemandCity city,
                                             DemandSource source, DemandSignalStatus status, Instant createdAt,
                                             Instant firstRaisedAt, Instant withdrawnAt, int reactivationCount) {
        return new DemandSignal(id, artistId, userId, city, source, status, createdAt, firstRaisedAt, withdrawnAt,
                reactivationCount);
    }

    public void withdraw() {
        if (status == DemandSignalStatus.WITHDRAWN) {
            throw new IllegalStateException("DemandSignal is already withdrawn: " + id);
        }
        this.status = DemandSignalStatus.WITHDRAWN;
        this.withdrawnAt = Instant.now();
    }

    public void reactivate(DemandCity city, DemandSource source) {
        if (status == DemandSignalStatus.ACTIVE) {
            throw new IllegalStateException("DemandSignal is already active: " + id);
        }
        Objects.requireNonNull(city, "city is required to reactivate a demand signal");
        this.status = DemandSignalStatus.ACTIVE;
        this.city = city;
        this.source = source;
        this.reactivationCount++;
        this.withdrawnAt = null;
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
    public Instant getWithdrawnAt() { return withdrawnAt; }
    public int getReactivationCount() { return reactivationCount; }
}
