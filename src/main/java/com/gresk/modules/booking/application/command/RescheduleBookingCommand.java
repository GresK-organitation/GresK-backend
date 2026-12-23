package com.gresk.modules.booking.application.command;

import java.time.Instant;
import java.util.UUID;

public record RescheduleBookingCommand(UUID bookingId, UUID promoterId, Instant newEventDate, String reason) {}
