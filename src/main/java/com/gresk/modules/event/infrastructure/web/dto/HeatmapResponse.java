package com.gresk.modules.event.infrastructure.web.dto;

import java.util.List;

public record HeatmapResponse(
        int year,
        int month,
        List<HeatmapDayResponse> days
) {}
