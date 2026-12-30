package com.gresk.modules.booking.domain.model.valueobject;

import com.gresk.modules.booking.domain.exception.MilestoneAlreadyCompletedException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Algo que hay que hacer antes o después del concierto, a unos días de su fecha.
 *
 * @param offsetDays  días respecto al concierto: -30 es un mes antes y 0, el mismo día
 * @param completedAt {@code null} si no está hecho
 */
public record Milestone(UUID id, MilestoneType type, String title, int offsetDays, Instant dueDate, MilestoneStatus status,
                        Instant completedAt, String notes) {

    public static Milestone schedule(MilestoneBlueprint blueprint, Instant eventDate) {
        return new Milestone(UUID.randomUUID(), blueprint.type(), blueprint.title(), blueprint.offsetDays(),
                eventDate.plus(blueprint.offsetDays(), ChronoUnit.DAYS), MilestoneStatus.PENDING, null, null);
    }

    public Milestone complete(String newNotes) {
        requireNotCompleted();
        return new Milestone(id, type, title, offsetDays, dueDate, MilestoneStatus.COMPLETED, Instant.now(), newNotes);
    }

    public Milestone skip(String reason) {
        requireNotCompleted();
        return new Milestone(id, type, title, offsetDays, dueDate, MilestoneStatus.SKIPPED, null, reason);
    }

    /** Lo que ya está hecho no se mueve. */
    public Milestone reschedule(Instant newEventDate) {
        if (status == MilestoneStatus.COMPLETED) return this;
        return new Milestone(id, type, title, offsetDays, newEventDate.plus(offsetDays, ChronoUnit.DAYS), status, null, notes);
    }

    private void requireNotCompleted() {
        if (status == MilestoneStatus.COMPLETED) throw new MilestoneAlreadyCompletedException(id);
    }
}
