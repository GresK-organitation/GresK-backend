package com.gresk.modules.passport.application.command;

import com.gresk.modules.passport.domain.model.LoyaltyLevel;

import java.util.UUID;

public record ConfigureEarlyAccessCommand(UUID promoterId, UUID eventId, boolean enabled, LoyaltyLevel minLevel, int quota) {}
