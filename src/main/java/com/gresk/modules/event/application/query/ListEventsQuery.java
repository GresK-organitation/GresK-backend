package com.gresk.modules.event.application.query;

import com.gresk.shared.domain.PageQuery;

import java.math.BigDecimal;
import java.time.Instant;

/** Búsqueda pública de eventos; los filtros a {@code null} no se aplican. */
public record ListEventsQuery(String genre, String city, Instant dateFrom, Instant dateTo, BigDecimal minPrice, BigDecimal maxPrice,
                              String artistName, String text, PageQuery page) {}
