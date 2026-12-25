package com.gresk.modules.discovery.domain.model.collection;

import com.gresk.modules.discovery.domain.model.profile.SizeTier;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;
import lombok.Getter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Un artista que ha descubierto una persona en Explora. Hay uno por persona y artista: lo que haga después solo suma acciones. Guarda el
 * tamaño que tenía el artista ese día, para poder decirle más adelante que lo vio antes.
 */
@Getter
public final class UserArtistDiscovery {

    private final UUID id;
    private final UserId userId;
    private final ArtistId artistId;
    private final SizeTier sizeTierAtDiscovery;
    private final Instant discoveredAt;
    private final Set<DiscoverySource> sources;

    private UserArtistDiscovery(UUID id, UserId userId, ArtistId artistId, SizeTier sizeTierAtDiscovery, Instant discoveredAt,
                                Set<DiscoverySource> sources) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.artistId = Objects.requireNonNull(artistId);
        this.sizeTierAtDiscovery = Objects.requireNonNull(sizeTierAtDiscovery);
        this.discoveredAt = Objects.requireNonNull(discoveredAt);
        this.sources = new HashSet<>(sources);
    }

    public static UserArtistDiscovery discover(UserId userId, ArtistId artistId, SizeTier currentTier, DiscoverySource source) {
        return new UserArtistDiscovery(UUID.randomUUID(), userId, artistId, currentTier, Instant.now(), Set.of(source));
    }

    /** Un descubrimiento ya guardado. */
    public static UserArtistDiscovery reconstitute(UUID id, UserId userId, ArtistId artistId, SizeTier sizeTierAtDiscovery,
                                                   Instant discoveredAt, Set<DiscoverySource> sources) {
        return new UserArtistDiscovery(id, userId, artistId, sizeTierAtDiscovery, discoveredAt, sources);
    }

    public void addSource(DiscoverySource source) {
        sources.add(source);
    }

    public void removeSource(DiscoverySource source) {
        sources.remove(source);
    }

    /**
     * El sello «Lo viste antes». Haberlo visto en directo después de descubrirlo pesa más que el que haya crecido.
     *
     * @param lastAttendance último concierto suyo al que fue esa persona; {@code null} si no ha ido a ninguno
     */
    public EarlyStamp stamp(SizeTier currentTier, Instant lastAttendance) {
        if (lastAttendance != null && lastAttendance.isAfter(discoveredAt)) return EarlyStamp.ATTENDED;
        return currentTier.compareTo(sizeTierAtDiscovery) > 0 ? EarlyStamp.GREW : EarlyStamp.NONE;
    }

    public Set<DiscoverySource> getSources() {
        return Set.copyOf(sources);
    }
}
