package com.gresk.modules.finance.api;

import java.math.BigDecimal;

/**
 * Un gasto de una producción.
 *
 * @param amount   el real o, si aún no hay factura, el previsto; sin IVA
 * @param variable si se previó como porcentaje de la taquilla
 * @param actual   si ya se debe de verdad: hay factura o caché firmado
 */
public record ProductionCost(CostSubcategory subcategory, BigDecimal amount, boolean variable, boolean actual) {}
