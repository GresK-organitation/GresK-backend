package com.gresk.modules.artist.infrastructure.persistence.entity.explore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "artist_explore_profile")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ArtistExploreProfileEntity {

    @Id
    @Column(name = "artist_id")
    private UUID artistId;

    @Column(nullable = false)
    private boolean visible;

    @Column(length = 100)
    private String city;

    /** Separadas por comas, para que la búsqueda de Explora las lea sin otra tabla. */
    @Column(name = "style_tags", length = 120)
    private String styleTags;

    @Column(name = "sounds_like", length = 130)
    private String soundsLike;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    public void update(ArtistExploreProfileEntity changed) {
        visible = changed.visible;
        city = changed.city;
        styleTags = changed.styleTags;
        soundsLike = changed.soundsLike;
        updatedAt = changed.updatedAt;
    }
}
