package com.gresk.modules.musicdna.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.UUID;

/** Un cálculo pasado. Solo se añaden, así que no lleva versión. */
@Entity
@Immutable
@Table(name = "user_music_dna_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserMusicDnaHistoryEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Embedded
    private MusicDnaSnapshot snapshot;

    public UserMusicDnaHistoryEntity(UUID userId, MusicDnaSnapshot snapshot) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.snapshot = snapshot;
    }
}
