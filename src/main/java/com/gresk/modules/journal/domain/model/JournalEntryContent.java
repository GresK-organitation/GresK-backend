package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;

import java.util.List;
import java.util.Objects;

/**
 * Lo que se puede corregir de una entrada. El artista va como texto libre, enlazado al catálogo o de las dos formas; el enlace al
 * evento es opcional. Solo son obligatorios el artista, la fecha y la visibilidad.
 */
public record JournalEntryContent(String artistName, ArtistId artistId, ApproxDate date, String venueName, String city, EventId eventId,
                                  String notes, List<RatingCriterion> criteria, MusicGenre genre, JournalVisibility visibility) {

    private static final int MAX_NOTES_LENGTH = 1000;
    private static final int MAX_CRITERIA = 10;

    public JournalEntryContent {
        Objects.requireNonNull(date, "La fecha es obligatoria");
        Objects.requireNonNull(visibility, "La visibilidad es obligatoria");
        if ((artistName == null || artistName.isBlank()) && artistId == null) throw new InvalidJournalEntryException("Indica el artista");
        if (notes != null && notes.length() > MAX_NOTES_LENGTH) {
            throw new InvalidJournalEntryException("Las notas no pueden superar " + MAX_NOTES_LENGTH + " caracteres.");
        }
        if (criteria.size() > MAX_CRITERIA) {
            throw new InvalidJournalEntryException("Puedes valorar hasta " + MAX_CRITERIA + " criterios.");
        }
        notes = notes == null || notes.isBlank() ? null : notes.strip();
        criteria = List.copyOf(criteria);
    }
}
