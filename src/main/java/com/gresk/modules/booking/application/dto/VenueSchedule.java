package com.gresk.modules.booking.application.dto;

import java.util.List;
import java.util.UUID;

/**
 * Las fechas reservadas en una sala.
 *
 * @param venueId {@code null} si no está en el catálogo
 */
public record VenueSchedule(UUID venueId, String venueName, List<BookingDetails> bookings) {}
