package com.gresk.modules.event.infrastructure.web.dto;

import java.time.LocalDate;

public record HeatmapDayResponse(LocalDate date, int eventCount, int avgOccupationPercentage) {}
