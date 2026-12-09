package com.gresk.modules.discovery.domain.model;

import com.gresk.modules.artist.domain.model.valueobject.ArtistId;
import com.gresk.modules.discovery.domain.model.valueobject.DiscoverySource;
import com.gresk.modules.user.domain.model.UserId;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Artista descubierto por un usuario en "El Descenso". Único por (usuario, artista):
 * las acciones posteriores solo añaden fuentes. El tier se congela en el momento del
 * primer descubrimiento para poder comprobar después si el artista ha crecido.
 */
public final class UserArtistDiscovery {

    private final UUID id;
    private final UserId userId;
    private final ArtistId artistId;
    private final SizeTier sizeTierAtDiscovery;
    private final Instant discoveredAt;
    private final Set<DiscoverySource> sources;

    private UserArtistDiscovery(UUID id, UserId userId, ArtistId artistId, SizeTier sizeTierAtDiscovery,
                                Instant discoveredAt, Set<DiscoverySource> sources) {
        this.id = Objects.requireNonNull(id);
        this.userId = Objects.requireNonNull(userId);
        this.artistId = Objects.requireNonNull(artistId);
        this.sizeTierAtDiscovery = Objects.requireNonNull(sizeTierAtDiscovery);
        this.discoveredAt = Objects.requireNonNull(discoveredAt);
        this.sources = new LinkedHashSet<>(sources);
    }

    public static UserArtistDiscovery create(UserId userId, ArtistId artistId, SizeTier currentTier,
                                             DiscoverySource source) {
        return new UserArtistDiscovery(UUID.randomUUID(), userId, artistId, currentTier, Instant.now(),
                Set.of(source));
    }

    public static UserArtistDiscovery reconstitute(UUID id, UserId userId, ArtistId artistId,
                                                   SizeTier sizeTierAtDiscovery, Instant discoveredAt,
                                                   Set<DiscoverySource> sources) {
        return new UserArtistDiscovery(id, userId, artistId, sizeTierAtDiscovery, discoveredAt, sources);
    }

    public void addSource(DiscoverySource source) {
        sources.add(source);
    }

    public void removeSource(DiscoverySource source) {
        sources.remove(source);
    }

    public boolean hasGrown(SizeTier currentTier) {
        return currentTier.compareTo(sizeTierAtDiscovery) > 0;
    }

    public UUID getId() { return id; }
    public UserId getUserId() { return userId; }
    public ArtistId getArtistId() { return artistId; }
    public SizeTier getSizeTierAtDiscovery() { return sizeTierAtDiscovery; }
    public Instant getDiscoveredAt() { return discoveredAt; }
    public Set<DiscoverySource> getSources() { return Collections.unmodifiableSet(sources); }
}
