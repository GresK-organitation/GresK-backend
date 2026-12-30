package com.gresk.modules.finance.api;

import java.math.BigDecimal;
import java.util.UUID;

/** Lo facturado a patrocinadores, barras o salas por un concierto en una moneda, sin IVA y con lo rectificado ya descontado. */
public record InvoicedIncome(UUID eventId, String currency, BigDecimal amount) {}
