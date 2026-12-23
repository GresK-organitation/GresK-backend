package com.gresk.modules.quotation.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SupplierUsageLineResponse(UUID eventId, String eventTitle, Instant eventDate, String description, int quantity, BigDecimal unitCost,
                                        String currency, BigDecimal subtotal) {}
