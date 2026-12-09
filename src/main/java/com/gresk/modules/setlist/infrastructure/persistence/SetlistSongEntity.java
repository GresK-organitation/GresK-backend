package com.gresk.modules.setlist.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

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
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "setlist_id", nullable = false)
    private SetlistEntity setlist;

    @Column(name = "artist", length = 120, nullable = false)
    private String artist;

    @Column(name = "track", length = 160, nullable = false)
    private String track;

    @Column(name = "spotify_track_id", length = 64)
    private String spotifyTrackId;

    @Column(name = "proposed_by", nullable = false)
    private UUID proposedBy;

    @Column(name = "position", nullable = false)
    private int position;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "setlist_song_upvotes",
            joinColumns = @JoinColumn(name = "song_id")
    )
    @Column(name = "user_id", nullable = false)
    private Set<UUID> upvotedBy = new HashSet<>();
}
