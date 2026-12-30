package com.gresk.modules.contract.infrastructure.web.dto;

import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record PerformanceResponse(String venue, LocalDate eventDate, Integer durationMinutes, @Schema(example = "22:00") String showTime) {

    /** {@code null} si no se ha indicado nada de la actuación. */
    public static PerformanceResponse of(PerformanceDetails performance) {
        return performance == null ? null : new PerformanceResponse(performance.venue(), performance.eventDate(),
                performance.durationMinutes(), performance.showTime());
    }
}
