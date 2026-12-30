package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

/** La actuación dentro del JSON de una versión, con la fecha en texto ({@code 2026-07-10}). */
public record PerformanceJson(String venue, @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDate eventDate, Integer durationMinutes,
                              String showTime) {}
