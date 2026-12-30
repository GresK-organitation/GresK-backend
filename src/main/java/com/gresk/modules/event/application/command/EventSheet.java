package com.gresk.modules.event.application.command;

import com.gresk.shared.domain.FileUpload;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Datos de la ficha de un evento. Un campo a {@code null} no se toca; una lista vacía sí vacía la que hubiera.
 *
 * @param currency solo cuenta si hay {@code price}; {@code null} = la que tuviera, o euros
 */
public record EventSheet(String title, String description, List<String> genres, BigDecimal price, String currency,
                         Integer totalCapacity, Instant eventDate, UUID venueId, List<UUID> artistIds, FileUpload coverImage) {}
