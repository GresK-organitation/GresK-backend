package com.gresk.modules.passport.application.command;

import java.util.UUID;

public record RedeemEarlyAccessCommand(UUID userId, UUID eventId) {}
