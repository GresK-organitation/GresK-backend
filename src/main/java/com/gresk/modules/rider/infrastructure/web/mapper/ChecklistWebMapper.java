package com.gresk.modules.rider.infrastructure.web.mapper;

import com.gresk.modules.rider.application.dto.ChecklistReview;
import com.gresk.modules.rider.application.dto.PendingRider;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistChanges;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistEntry;
import com.gresk.modules.rider.infrastructure.web.dto.ChecklistResponse;
import com.gresk.modules.rider.infrastructure.web.dto.ChecklistResponse.ChangesResponse;
import com.gresk.modules.rider.infrastructure.web.dto.ChecklistResponse.EntryResponse;
import com.gresk.modules.rider.infrastructure.web.dto.PendingRiderResponse;
import com.gresk.modules.rider.infrastructure.web.dto.RiderAlertResponse;
import org.springframework.stereotype.Component;

@Component
public class ChecklistWebMapper {

    public ChecklistResponse toResponse(EventRiderChecklist checklist) {
        return toResponse(new ChecklistReview(checklist, ChecklistChanges.NONE));
    }

    public ChecklistResponse toResponse(ChecklistReview review) {
        EventRiderChecklist checklist = review.checklist();
        ChecklistChanges changes = review.changes();
        return new ChecklistResponse(checklist.getId().value(), checklist.getEventId().value(), checklist.getRiderId().value(),
                checklist.completionPercent(), checklist.getItems().stream().map(ChecklistWebMapper::toResponse).toList(),
                checklist.getAlertSentAt(), checklist.getCreatedAt(), checklist.getUpdatedAt(),
                new ChangesResponse(changes.added(), changes.changed(), changes.removed()));
    }

    public RiderAlertResponse toResponse(RiderAlert alert) {
        return new RiderAlertResponse(alert.getId().value(), alert.getPromoterId().value(), alert.getEventId().value(),
                alert.getRiderId().value(), alert.getMessage(), alert.isRead(), alert.getCreatedAt());
    }

    public PendingRiderResponse toResponse(PendingRider pending) {
        return new PendingRiderResponse(pending.eventId(), pending.eventTitle(), pending.eventDate(), pending.riderId(), pending.riderName(),
                pending.unconfirmedRequiredCount(), pending.totalRequiredCount(), pending.completionPercent());
    }

    private static EntryResponse toResponse(ChecklistEntry entry) {
        return new EntryResponse(entry.entryId(), entry.category(), entry.description(), entry.quantity(), entry.required(),
                entry.confirmed(), entry.confirmedAt(), entry.confirmedNotes());
    }
}
