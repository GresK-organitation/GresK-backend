package com.gresk.modules.contract.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PerformanceEmbeddable {

    @Column(name = "perf_venue")
    private String venue;

    @Column(name = "perf_event_date")
    private LocalDate eventDate;

    @Column(name = "perf_duration_minutes")
    private Integer durationMinutes;

    @Column(name = "perf_show_time", length = 20)
    private String showTime;
}
