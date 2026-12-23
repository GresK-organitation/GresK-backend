package com.gresk.modules.show.application.command;

import java.time.Instant;
import java.util.UUID;

public record CreateShowCommand(UUID promoterId, String name, Instant tentativeDate) {}
