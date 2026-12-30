package com.gresk.modules.show.application.command;

import java.time.Instant;
import java.util.UUID;

public record UpdateShowDetailsCommand(UUID showId, UUID promoterId, String name, Instant scheduledDate) {}
