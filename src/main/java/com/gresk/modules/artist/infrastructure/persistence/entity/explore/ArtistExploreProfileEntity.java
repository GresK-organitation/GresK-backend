package com.gresk.modules.artist.infrastructure.persistence.entity.explore;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "artist_explore_profile")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class ArtistExploreProfileEntity {

    @Id
    @Column(name = "artist_id", columnDefinition = "UUID")
    private UUID artistId;

    @Column(nullable = false)
    private boolean visible;

    @Column(length = 100)
    private String city;

    @Column(name = "style_tags", length = 120)
    private String styleTags;

    @Column(name = "sounds_like", length = 130)
    private String soundsLike;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
