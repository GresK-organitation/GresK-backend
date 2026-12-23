package com.gresk.modules.show.application.command;

import java.math.BigDecimal;
import java.util.UUID;

public record SettleShowCommand(UUID showId, UUID promoterId, int actualAttendance, BigDecimal actualRevenue, BigDecimal actualCosts) {}
