package com.gresk.modules.booking.infrastructure.web.dto;

import com.gresk.modules.booking.domain.model.valueobject.DaySheet;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetEntry;
import com.gresk.modules.booking.domain.model.valueobject.DaySheetItemType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record UpdateDaySheetRequest(@NotNull LocalDate showDate, @Size(max = 200) List<@NotNull @Valid DaySheetEntryRequest> entries) {

    public record DaySheetEntryRequest(
            @Schema(type = "string", example = "18:30", description = "Hora del recinto") @NotNull LocalTime time,
            @NotNull DaySheetItemType type,
            @NotBlank @Size(max = 255) String label,
            @Size(max = 2000) String notes) {}

    public DaySheet toDaySheet() {
        return new DaySheet(showDate, entries == null ? List.of() : entries.stream()
                .map(entry -> new DaySheetEntry(entry.time(), entry.type(), entry.label(), entry.notes())).toList());
    }
}
