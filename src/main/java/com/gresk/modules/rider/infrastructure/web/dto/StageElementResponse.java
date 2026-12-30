package com.gresk.modules.rider.infrastructure.web.dto;

import com.gresk.modules.rider.domain.model.valueobject.StageElementType;

import java.util.UUID;

public record StageElementResponse(UUID elementId, StageElementType type, double xPercent, double yPercent, int rotationDegrees, String label) {}
