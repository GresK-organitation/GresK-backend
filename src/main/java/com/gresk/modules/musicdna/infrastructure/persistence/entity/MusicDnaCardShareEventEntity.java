package com.gresk.modules.musicdna.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "music_dna_card_share_event")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MusicDnaCardShareEventEntity {

    @Id
    private UUID id;

    @Column(name = "card_id", nullable = false)
    private UUID cardId;

    @Column(name = "channel", nullable = false, length = 50)
    private String channel;

    @Column(name = "shared_at", nullable = false)
    private Instant sharedAt;
}
