package com.gresk.modules.journal.application.usecase;

import com.gresk.modules.journal.domain.model.JournalEntry;

public record FollowingJournalEntry(JournalEntry entry, String authorName) {}
