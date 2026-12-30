package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.artist.api.ArtistApi;
import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.journal.application.command.JournalEntrySheet;
import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.modules.journal.domain.model.ApproxDate;
import com.gresk.modules.journal.domain.model.JournalEntryContent;
import com.gresk.modules.journal.domain.model.RatingCriterion;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.EventId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** Convierte lo que escribe el fan en el contenido de una entrada, comprobando que el artista y el evento que enlaza existen. */
@Component
@RequiredArgsConstructor
class JournalContentFactory {

    private final ArtistApi artists;
    private final EventApi events;

    JournalEntryContent from(JournalEntrySheet sheet) {
        if (sheet.artistId() != null && artists.find(sheet.artistId()).isEmpty()) {
            throw new InvalidJournalEntryException("No encontramos el artista indicado.");
        }
        if (sheet.eventId() != null && !events.exists(sheet.eventId())) {
            throw new InvalidJournalEntryException("No encontramos el evento indicado.");
        }
        List<RatingCriterion> criteria = sheet.criteria().stream()
                .map(criterion -> new RatingCriterion(criterion.label(), criterion.value())).toList();
        return new JournalEntryContent(sheet.artistName(), sheet.artistId() == null ? null : ArtistId.of(sheet.artistId()),
                new ApproxDate(sheet.date(), sheet.datePrecision()), sheet.venueName(), sheet.city(),
                sheet.eventId() == null ? null : new EventId(sheet.eventId()), sheet.notes(), criteria, sheet.genre(), sheet.visibility());
    }
}
