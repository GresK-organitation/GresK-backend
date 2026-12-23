package com.gresk.modules.booking.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetItemType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record DaySheetResponse(LocalDate showDate, @Schema(description = "Por hora") List<DaySheetEntryResponse> entries) {

    public record DaySheetEntryResponse(
            @Schema(type = "string", example = "18:30") @JsonFormat(pattern = "HH:mm") LocalTime time,
            DaySheetItemType type, String label, String notes) {}
}
