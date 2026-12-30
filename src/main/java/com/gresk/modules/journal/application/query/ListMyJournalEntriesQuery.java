package com.gresk.modules.journal.application.query;

import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.PageQuery;

import java.time.LocalDate;
import java.util.UUID;

/** Cada filtro que es {@code null} no filtra. */
public record ListMyJournalEntriesQuery(UUID userId, UUID artistId, MusicGenre genre, LocalDate from, LocalDate to, PageQuery page) {}
