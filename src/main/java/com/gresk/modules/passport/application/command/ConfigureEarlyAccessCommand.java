package com.gresk.modules.passport.application.command;

import java.util.UUID;

public record ConfigureEarlyAccessCommand(UUID promoterId, UUID eventId, boolean enabled, String minLevel, int quota) {}
