package com.gresk.modules.logistics.infrastructure.web.dto;

import com.gresk.modules.logistics.domain.model.valueobject.PoiCategory;

public record PointOfInterestResponse(String name, PoiCategory category, String address, Double latitude, Double longitude, String notes) {}
