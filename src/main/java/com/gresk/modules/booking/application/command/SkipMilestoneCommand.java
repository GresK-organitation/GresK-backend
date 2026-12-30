package com.gresk.modules.booking.application.command;

import java.util.UUID;

public record SkipMilestoneCommand(UUID bookingId, UUID milestoneId, UUID promoterId, String reason) {}
