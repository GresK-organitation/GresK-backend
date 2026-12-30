package com.gresk.modules.setlist.infrastructure.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "setlist_songs")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SetlistSongEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "setlist_id", nullable = false, updatable = false)
    private SetlistEntity setlist;

    @Column(nullable = false, length = 120, updatable = false)
    private String artist;

    @Column(nullable = false, length = 160, updatable = false)
    private String track;

    @Column(name = "spotify_track_id", length = 64, updatable = false)
    private String spotifyTrackId;

    @Column(name = "proposed_by", nullable = false, updatable = false)
    private UUID proposedBy;

    @Column(nullable = false, updatable = false)
    private int position;

    /** Quién la ha votado. Por lotes: los votos de un setlist entero (60 canciones como mucho) salen en una consulta. */
    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "setlist_song_upvotes", joinColumns = @JoinColumn(name = "song_id"))
    @Column(name = "user_id", nullable = false)
    @BatchSize(size = 60)
    private Set<UUID> upvotedBy = new HashSet<>();

    @Version
    private Long version;

    /** Los votos solo se añaden. */
    public void addUpvotes(Set<UUID> voters) {
        upvotedBy.addAll(voters);
    }
}
