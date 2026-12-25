package com.gresk.modules.setlist.application.command;

import java.util.UUID;

public record ConfirmSetlistCommand(UUID eventId, UUID promoterId) {}
