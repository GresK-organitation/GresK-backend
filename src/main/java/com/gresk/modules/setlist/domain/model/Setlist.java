package com.gresk.modules.setlist.domain.model;

import com.gresk.modules.event.domain.model.EventId;
import com.gresk.modules.setlist.domain.exception.InvalidSetlistException;
import com.gresk.modules.setlist.domain.exception.SetlistSongNotFoundException;
import com.gresk.modules.user.domain.model.UserId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Repertorio colaborativo de un evento: "proponer + votar", nunca editar o
 * borrar la propuesta de otro. El orden que ve el usuario final es siempre
 * por upvotes (getSongsRankedByUpvotes) — no hay reordenación manual en el MVP.
 */
public final class Setlist {

    private static final int MAX_SONGS = 60;

    private final SetlistId id;
    private final EventId   eventId;
    private final Instant   createdAt;

    private final List<SetlistSong> songs;
    private SetlistStatus status;
    private Instant       updatedAt;

    private Setlist(SetlistId id, EventId eventId, Instant createdAt,
                     List<SetlistSong> songs, SetlistStatus status, Instant updatedAt) {
        this.id        = Objects.requireNonNull(id, "SetlistId is required");
        this.eventId   = Objects.requireNonNull(eventId, "EventId is required");
        this.createdAt = Objects.requireNonNull(createdAt, "CreatedAt is required");
        this.songs     = new ArrayList<>(Objects.requireNonNull(songs, "songs is required"));
        this.status    = Objects.requireNonNull(status, "SetlistStatus is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "UpdatedAt is required");
    }

    public static Setlist openFor(EventId eventId) {
        Instant now = Instant.now();
        return new Setlist(SetlistId.generate(), eventId, now, new ArrayList<>(), SetlistStatus.DRAFT, now);
    }

    public static Setlist reconstitute(SetlistId id, EventId eventId, Instant createdAt,
                                        List<SetlistSong> songs, SetlistStatus status, Instant updatedAt) {
        return new Setlist(id, eventId, createdAt, songs, status, updatedAt);
    }

    // ── Behaviours ────────────────────────────────────────────────────────────

    public SetlistSong proposeSong(UserId proposedBy, SongTitle title, String spotifyTrackId) {
        requireDraft();
        if (songs.size() >= MAX_SONGS) {
            throw new InvalidSetlistException("Un setlist admite hasta " + MAX_SONGS + " canciones");
        }
        SetlistSong song = SetlistSong.propose(title, spotifyTrackId, proposedBy, songs.size());
        songs.add(song);
        touch();
        return song;
    }

    public void upvote(SetlistSongId songId, UserId voter) {
        requireDraft();
        int index = indexOf(songId);
        songs.set(index, songs.get(index).upvoteBy(voter));
        touch();
    }

    public void confirm() {
        requireDraft();
        if (songs.isEmpty()) {
            throw new InvalidSetlistException("No se puede confirmar un setlist vacío");
        }
        this.status = SetlistStatus.CONFIRMED;
        touch();
    }

    private int indexOf(SetlistSongId songId) {
        for (int i = 0; i < songs.size(); i++) {
            if (songs.get(i).id().equals(songId)) return i;
        }
        throw new SetlistSongNotFoundException("Song not found: " + songId);
    }

    private void requireDraft() {
        if (status != SetlistStatus.DRAFT) {
            throw new InvalidSetlistException("Este setlist está cerrado y ya no se puede editar");
        }
    }

    private void touch() { this.updatedAt = Instant.now(); }

    // ── Getters ───────────────────────────────────────────────────────────────

    public SetlistId     getId()        { return id; }
    public EventId        getEventId()   { return eventId; }
    public SetlistStatus getStatus()    { return status; }
    public Instant        getCreatedAt() { return createdAt; }
    public Instant        getUpdatedAt() { return updatedAt; }

    public List<SetlistSong> getSongs() { return Collections.unmodifiableList(songs); }

    /** Orden real que ve el usuario: por upvotes desc — sin reordenación manual en el MVP. */
    public List<SetlistSong> getSongsRankedByUpvotes() {
        return songs.stream()
                .sorted(Comparator.comparingInt(SetlistSong::upvotes).reversed())
                .toList();
    }
}
