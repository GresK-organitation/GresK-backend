package com.gresk.modules.musicdna.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

/** El ADN musical actual de una persona: una fila que se sustituye en cada cálculo. */
@Entity
@Table(name = "user_music_dna")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserMusicDnaEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true, updatable = false)
    private UUID userId;

    @Embedded
    private MusicDnaSnapshot snapshot;

    @Version
    private Long version;

    public UserMusicDnaEntity(UUID userId) {
        this.id = UUID.randomUUID();
        this.userId = userId;
    }

    public void replaceWith(MusicDnaSnapshot snapshot) {
        this.snapshot = snapshot;
    }
}
