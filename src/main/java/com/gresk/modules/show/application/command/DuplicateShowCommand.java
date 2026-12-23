package com.gresk.modules.show.application.command;

import java.util.UUID;

public record DuplicateShowCommand(UUID showId, UUID promoterId, String newName) {}
