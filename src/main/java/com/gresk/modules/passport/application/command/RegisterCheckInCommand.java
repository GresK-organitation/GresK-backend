package com.gresk.modules.passport.application.command;

import java.util.UUID;

public record RegisterCheckInCommand(UUID userId, UUID ticketId, UUID eventId) {}
