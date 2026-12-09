package com.gresk.modules.journal.infrastructure.web;

public record FollowingJournalEntryResponse(
        JournalEntryResponse entry,
        String authorName
) {}
