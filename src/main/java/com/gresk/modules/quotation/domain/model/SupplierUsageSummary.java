package com.gresk.modules.quotation.domain.model;

import com.gresk.shared.domain.valueobject.Money;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Cuánto se ha contado con un proveedor.
 *
 * @param totals     lo presupuestado con él, un importe por moneda
 * @param lastUsedAt la fecha del último concierto en el que está
 */
public record SupplierUsageSummary(UUID supplierId, int eventsCount, List<Money> totals, Instant lastUsedAt, String lastEventTitle) {}
