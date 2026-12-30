package com.gresk.modules.journal.application.command;

import com.gresk.modules.journal.domain.model.DatePrecision;
import com.gresk.modules.journal.domain.model.JournalVisibility;
import com.gresk.shared.domain.MusicGenre;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Lo que escribe el fan en el formulario. Solo son obligatorios el artista (por nombre o por id), la fecha y la visibilidad. */
public record JournalEntrySheet(String artistName, UUID artistId, LocalDate date, DatePrecision datePrecision, String venueName, String city,
                                UUID eventId, String notes, List<RatingCriterionInput> criteria, MusicGenre genre,
                                JournalVisibility visibility) {}
