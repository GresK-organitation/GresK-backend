package com.gresk.modules.show.application.command;

import java.time.Duration;
import java.util.UUID;

public record PlaceHoldCommand(UUID showId, UUID promoterId, Duration duration) {}
