package com.gresk.modules.journal.application.command;

import com.gresk.modules.journal.domain.model.JournalEntrySource;

import java.util.UUID;

public record CreateJournalEntryCommand(UUID userId, JournalEntrySource source, JournalEntrySheet sheet) {}
