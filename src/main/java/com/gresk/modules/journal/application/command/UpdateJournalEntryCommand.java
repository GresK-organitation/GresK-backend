package com.gresk.modules.journal.application.command;

import java.util.UUID;

public record UpdateJournalEntryCommand(UUID entryId, UUID userId, JournalEntrySheet sheet) {}
