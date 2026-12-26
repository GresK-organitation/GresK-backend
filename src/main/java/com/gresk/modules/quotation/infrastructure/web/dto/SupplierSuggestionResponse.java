package com.gresk.modules.quotation.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record SupplierSuggestionResponse(UUID lineId, UUID supplierId, String supplierName, UUID catalogItemId, String itemName,
                                         BigDecimal unitCostAmount, String unitCostCurrency) {}
