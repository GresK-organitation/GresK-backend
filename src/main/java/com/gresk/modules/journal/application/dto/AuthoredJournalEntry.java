package com.gresk.modules.journal.application.dto;

import com.gresk.modules.journal.domain.model.JournalEntry;

/** Una entrada y el nombre de quien la escribió. */
public record AuthoredJournalEntry(JournalEntry entry, String authorName) {}
