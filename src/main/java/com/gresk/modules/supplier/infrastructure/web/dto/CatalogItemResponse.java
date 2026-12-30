package com.gresk.modules.supplier.infrastructure.web.dto;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.domain.model.valueobject.PricingUnit;

import java.math.BigDecimal;
import java.util.UUID;

public record CatalogItemResponse(UUID id, SupplierCategory category, String itemName, BigDecimal unitPriceAmount, String unitPriceCurrency,
                                  PricingUnit pricingUnit, Integer leadTimeDays, boolean active, String notes) {}
