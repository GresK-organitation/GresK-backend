package com.gresk.modules.booking.infrastructure.persistence.entity;

import com.gresk.modules.booking.domain.model.valueobject.MilestoneStatus;
import com.gresk.modules.booking.domain.model.valueobject.MilestoneType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "booking_milestones")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BookingMilestoneEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", updatable = false, nullable = false)
    private BookingEntity booking;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false, nullable = false, length = 30)
    private MilestoneType type;

    @Column(updatable = false, nullable = false) private String title;
    @Column(name = "offset_days", updatable = false, nullable = false) private int offsetDays;
    @Column(name = "due_date", nullable = false) private Instant dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MilestoneStatus status;

    @Column(name = "completed_at") private Instant completedAt;
    @Column(columnDefinition = "TEXT") private String notes;

    void update(BookingMilestoneEntity changed) {
        dueDate = changed.dueDate;
        status = changed.status;
        completedAt = changed.completedAt;
        notes = changed.notes;
    }
}
