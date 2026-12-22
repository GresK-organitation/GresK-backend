package com.gresk.modules.setlist.domain.model;

import com.gresk.modules.setlist.domain.exception.InvalidSetlistException;
import com.gresk.modules.setlist.domain.exception.SetlistSongNotFoundException;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.UserId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Las canciones que sonaron en un concierto, reconstruidas entre el público: se proponen y se votan, pero nadie edita ni borra la
 * propuesta de otro. Cuando la promotora lo confirma, queda cerrado.
 */
public final class Setlist {

    private static final int MAX_SONGS = 60;

    private final SetlistId id;
    private final EventId eventId;
    private final Instant createdAt;
    private final List<SetlistSong> songs;
    private SetlistStatus status;
    private Instant updatedAt;

    private Setlist(SetlistId id, EventId eventId, Instant createdAt, List<SetlistSong> songs, SetlistStatus status, Instant updatedAt) {
        this.id = id;
        this.eventId = eventId;
        this.createdAt = createdAt;
        this.songs = new ArrayList<>(songs);
        this.status = status;
        this.updatedAt = updatedAt;
    }

    public static Setlist openFor(EventId eventId) {
        Instant now = Instant.now();
        return new Setlist(SetlistId.generate(), eventId, now, List.of(), SetlistStatus.DRAFT, now);
    }

    /** Un setlist ya guardado, con las canciones en el orden en que se propusieron. */
    public static Setlist reconstitute(SetlistId id, EventId eventId, Instant createdAt, List<SetlistSong> songs, SetlistStatus status,
                                       Instant updatedAt) {
        return new Setlist(id, eventId, createdAt, songs, status, updatedAt);
    }

    public void proposeSong(UserId proposedBy, SongTitle title, String spotifyTrackId) {
        requireDraft();
        if (songs.size() >= MAX_SONGS) throw new InvalidSetlistException("Un setlist admite hasta " + MAX_SONGS + " canciones");
        songs.add(SetlistSong.propose(title, spotifyTrackId, proposedBy, songs.size()));
        updatedAt = Instant.now();
    }

    public void upvote(SetlistSongId songId, UserId voter) {
        requireDraft();
        SetlistSong song = songs.stream().filter(candidate -> candidate.id().equals(songId)).findFirst()
                .orElseThrow(SetlistSongNotFoundException::new);
        songs.set(songs.indexOf(song), song.upvoteBy(voter));
        updatedAt = Instant.now();
    }

    public void confirm() {
        requireDraft();
        if (songs.isEmpty()) throw new InvalidSetlistException("No se puede confirmar un setlist vacío");
        status = SetlistStatus.CONFIRMED;
        updatedAt = Instant.now();
    }

    private void requireDraft() {
        if (status != SetlistStatus.DRAFT) throw new InvalidSetlistException("Este setlist está cerrado y ya no se puede editar");
    }

    /** De más a menos votada; a igualdad de votos, la que se propuso antes. */
    public List<SetlistSong> getSongsRankedByUpvotes() {
        return songs.stream().sorted(Comparator.comparingInt(SetlistSong::upvotes).reversed()).toList();
    }

    public SetlistId getId()            { return id; }
    public EventId getEventId()         { return eventId; }
    public SetlistStatus getStatus()    { return status; }
    public Instant getCreatedAt()       { return createdAt; }
    public Instant getUpdatedAt()       { return updatedAt; }
    public List<SetlistSong> getSongs() { return Collections.unmodifiableList(songs); }
}
