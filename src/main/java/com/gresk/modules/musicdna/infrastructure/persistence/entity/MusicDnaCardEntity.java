package com.gresk.modules.musicdna.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "music_dna_card")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
