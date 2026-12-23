package com.gresk.modules.musicdna.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

/** Una vez que se ha compartido una carta. Solo se añaden, así que no lleva versión. */
@Entity
@Immutable
@Table(name = "music_dna_card_share_event")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MusicDnaCardShareEventEntity {

    @Id
    private UUID id;

    @Column(name = "card_id", nullable = false)
    private UUID cardId;

    @Column(name = "channel", nullable = false, length = 50)
    private String channel;

    @Column(name = "shared_at", nullable = false)
    private Instant sharedAt;

    public MusicDnaCardShareEventEntity(UUID cardId, String channel) {
        this.id = UUID.randomUUID();
        this.cardId = cardId;
        this.channel = channel;
        this.sharedAt = Instant.now();
    }
}
