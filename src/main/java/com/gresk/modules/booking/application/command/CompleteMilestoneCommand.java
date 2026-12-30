package com.gresk.modules.booking.application.command;

import java.util.UUID;

public record CompleteMilestoneCommand(UUID bookingId, UUID milestoneId, UUID promoterId, String notes) {}
