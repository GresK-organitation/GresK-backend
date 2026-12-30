package com.gresk.modules.show.api;

import java.time.Instant;
import java.util.UUID;

/**
 * Una producción en una línea.
 *
 * @param status   el nombre de su estado, por ejemplo {@code EN_VENTA}
 * @param date     {@code null} si no tiene
 * @param capacity el aforo elegido; {@code null} si no tiene
 * @param venueId  {@code null} si no tiene sala o no es del catálogo
 * @param eventId  su ficha de venta; {@code null} si aún no la tiene
 */
public record ShowSummaryView(UUID id, String name, String status, Instant date, String venueName, Integer capacity, UUID venueId, UUID eventId) {}
