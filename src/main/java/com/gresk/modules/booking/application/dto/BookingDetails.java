package com.gresk.modules.booking.application.dto;

import com.gresk.modules.booking.domain.model.Booking;

/**
 * Una reserva y el nombre de su artista.
 *
 * @param artistName {@code null} si el artista ya no existe
 */
public record BookingDetails(Booking booking, String artistName) {}
