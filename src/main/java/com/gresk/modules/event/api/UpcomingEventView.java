package com.gresk.modules.event.api;

import com.gresk.shared.domain.MusicGenre;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/** @param price el que se paga ahora mismo, con el descuento si lo hay; {@code null} si no tiene */
public record UpcomingEventView(UUID id, String title, String venueName, String city, Instant date, String coverAssetId,
                                Set<MusicGenre> genres, BigDecimal price) {}
