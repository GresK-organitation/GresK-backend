package com.gresk.modules.artist.infrastructure.web.dto.metrics;

import com.gresk.modules.artist.domain.model.metrics.TourPerformanceRecord;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TourPerformanceResponse(
        UUID eventId, String eventTitle, LocalDate eventDate, String city, String venue, Integer capacity, Integer ticketsSold,
        @Schema(description = "null si el evento no tiene precio") BigDecimal grossRevenue, String revenueCurrency,
        @Schema(description = "null si no hay contrato") BigDecimal feePaid, String feeCurrency,
        @Schema(description = "Entradas menos caché; null si falta alguno o las monedas no coinciden") BigDecimal estimatedMargin,
        @Schema(description = "Estado del contrato, o NO_CONTRACT", example = "SIGNED") String contractStatus) {

    public static TourPerformanceResponse of(TourPerformanceRecord show) {
        return new TourPerformanceResponse(show.eventId(), show.eventTitle(), show.eventDate(), show.city(), show.venue(),
                show.capacity(), show.ticketsSold(), show.grossRevenue(), show.revenueCurrency(), show.feePaid(), show.feeCurrency(),
                show.estimatedMargin(), show.contractStatus());
    }
}
