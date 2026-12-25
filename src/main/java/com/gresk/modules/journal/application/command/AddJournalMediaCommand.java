package com.gresk.modules.journal.application.command;

import com.gresk.modules.journal.domain.model.JournalMediaType;
import com.gresk.shared.domain.FileUpload;

import java.util.UUID;

public record AddJournalMediaCommand(UUID entryId, UUID userId, JournalMediaType mediaType, FileUpload file) {}
