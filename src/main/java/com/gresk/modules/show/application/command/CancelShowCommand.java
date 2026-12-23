package com.gresk.modules.show.application.command;

import java.util.UUID;

/** @param reason {@code null} si no se indica */
public record CancelShowCommand(UUID showId, UUID promoterId, String reason) {}
