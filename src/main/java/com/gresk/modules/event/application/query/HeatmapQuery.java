package com.gresk.modules.event.application.query;

import java.time.YearMonth;
import java.util.UUID;

public record HeatmapQuery(UUID promoterId, YearMonth month) {}
