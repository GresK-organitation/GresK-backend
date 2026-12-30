package com.gresk.modules.supplier.infrastructure.web.dto;

import com.gresk.modules.supplier.api.SupplierCategory;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record SupplierResponse(UUID id, UUID promoterId, String name, Set<SupplierCategory> specialties, String contactName, String contactEmail,
                               String contactPhone, String serviceCity, boolean active, List<CatalogItemResponse> catalog, Instant createdAt) {}
