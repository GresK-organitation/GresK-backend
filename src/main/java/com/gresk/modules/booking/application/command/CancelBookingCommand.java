package com.gresk.modules.booking.application.command;

import java.util.UUID;

public record CancelBookingCommand(UUID bookingId, UUID promoterId, String reason) {}
