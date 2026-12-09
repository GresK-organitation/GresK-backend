package com.gresk.modules.discovery.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "user_artist_discovery")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_artist_discovery_sources", joinColumns = @JoinColumn(name = "discovery_id"))
    @Column(name = "source", nullable = false, length = 20)
    @Builder.Default
    private Set<String> sources = new HashSet<>();
}
