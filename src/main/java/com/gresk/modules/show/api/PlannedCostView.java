package com.gresk.modules.show.api;

import java.math.BigDecimal;

/**
 * Un coste del simulador de una producción.
 *
 * @param category el nombre de su categoría, por ejemplo {@code VENUE_RENTAL}
 * @param amount   el total: si es por asistente, ya multiplicado por la asistencia prevista
 */
public record PlannedCostView(String category, String label, BigDecimal amount) {}
