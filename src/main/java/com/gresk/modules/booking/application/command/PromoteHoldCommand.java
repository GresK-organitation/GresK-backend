package com.gresk.modules.booking.application.command;

import com.gresk.modules.booking.domain.model.BookingStatus;

import java.time.Instant;
import java.util.UUID;

/** @param newHoldExpiresAt solo hace falta para pasar a segunda opción */
public record PromoteHoldCommand(UUID bookingId, UUID promoterId, BookingStatus targetStatus, Instant newHoldExpiresAt) {}
