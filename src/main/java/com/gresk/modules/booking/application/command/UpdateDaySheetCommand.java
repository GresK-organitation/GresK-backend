package com.gresk.modules.booking.application.command;

import com.gresk.modules.booking.domain.model.valueobject.DaySheet;

import java.util.UUID;

public record UpdateDaySheetCommand(UUID bookingId, UUID promoterId, DaySheet daySheet) {}
