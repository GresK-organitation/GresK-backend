package com.gresk.modules.journal.domain.port.out;

import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.UserId;

import java.time.LocalDate;

/** Qué entradas de una persona se piden; cada filtro que es {@code null} no filtra. */
public record JournalEntryFilter(UserId userId, ArtistId artistId, MusicGenre genre, LocalDate from, LocalDate to) {}
