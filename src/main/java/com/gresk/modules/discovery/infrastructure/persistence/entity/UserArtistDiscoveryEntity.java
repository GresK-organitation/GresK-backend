package com.gresk.modules.discovery.infrastructure.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "user_artist_discovery")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class UserArtistDiscoveryEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "artist_id", nullable = false)
    private UUID artistId;

    @Column(name = "size_tier_at_discovery", nullable = false, length = 20)
    private String sizeTierAtDiscovery;

    @Column(name = "discovered_at", nullable = false)
    private Instant discoveredAt;

    @ElementCollection
    @BatchSize(size = 100)
    @CollectionTable(name = "user_artist_discovery_sources", joinColumns = @JoinColumn(name = "discovery_id"))
    @Column(name = "source", nullable = false, length = 20)
    @Builder.Default
    private Set<String> sources = new HashSet<>();

    @Version
    private Long version;

    /** Copia lo que puede cambiar. */
    public void update(UserArtistDiscoveryEntity changed) {
        sources.retainAll(changed.sources);
        sources.addAll(changed.sources);
    }
}
