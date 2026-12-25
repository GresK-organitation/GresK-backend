package com.gresk.modules.overview.infrastructure.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** @param rider {@code null} si no tiene */
public record ShowOverviewResponse(Show show, List<ContractSummaryResponse> contracts, List<EmailSummaryResponse> emails,
                                   List<Installment> installments, Rider rider, List<Task> tasks, List<String> artists, Readiness readiness) {

    /** @param linkedEventId su ficha de venta; {@code null} si aún no la tiene */
    public record Show(UUID id, String name, @Schema(example = "CONFIRMADO") String status, Instant scheduledDate, String venueName,
                       Integer confirmedCapacity, UUID venueId, UUID linkedEventId) {}

    public record Installment(UUID id, UUID contractId, @Schema(example = "DEPOSIT") String purpose, BigDecimal amount, String currency,
                              LocalDate dueDate, @Schema(example = "PENDING") String status) {}

    /**
     * @param requiredTotal       lo imprescindible
     * @param requiredUnconfirmed cuánto de eso falta por confirmar
     */
    public record Rider(int requiredTotal, int requiredUnconfirmed) {}

    public record Task(UUID id, String title, Instant startAt) {}

    /** @param nextStatus {@code null} si ya no hay siguiente paso */
    public record Readiness(@Schema(example = "EN_VENTA") String nextStatus, List<Requirement> requirements) {}

    /** @param required si no lo es, solo conviene tenerlo */
    public record Requirement(@Schema(example = "venue") String key, @Schema(example = "Recinto y aforo") String label, boolean done, boolean required) {}
}
