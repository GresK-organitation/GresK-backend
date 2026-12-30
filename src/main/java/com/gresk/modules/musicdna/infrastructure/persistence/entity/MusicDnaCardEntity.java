package com.gresk.modules.musicdna.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

/** Una carta no cambia nunca, así que no lleva versión. */
@Entity
@Immutable
@Table(name = "music_dna_card")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MusicDnaCardEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "share_token", nullable = false, unique = true, length = 64)
    private String shareToken;

    @Column(name = "image_asset_id", nullable = false)
    private String imageAssetId;

    @Column(name = "summary_phrase", nullable = false, length = 200)
    private String summaryPhrase;

    @Column(name = "source_dna_calculated_at", nullable = false)
    private Instant sourceDnaCalculatedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
