package com.gresk.modules.rider.infrastructure.persistence.mapper;

import com.gresk.modules.rider.domain.model.ChecklistId;
import com.gresk.modules.rider.domain.model.EventRiderChecklist;
import com.gresk.modules.rider.domain.model.valueobject.ChecklistEntry;
import com.gresk.modules.rider.infrastructure.persistence.entity.ChecklistEntity;
import com.gresk.modules.rider.infrastructure.persistence.entity.ChecklistEntryEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.RiderId;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ChecklistEntityMapper {

    public EventRiderChecklist toDomain(ChecklistEntity entity) {
        List<ChecklistEntry> items = entity.getItems().stream().map(entry -> new ChecklistEntry(entry.getEntryId(), entry.getItemId(),
                entry.getCategory(), entry.getDescription(), entry.getQuantity(), entry.isRequired(), entry.isConfirmed(),
                entry.getConfirmedAt(), entry.getConfirmedNotes())).toList();
        return EventRiderChecklist.reconstitute(new ChecklistId(entity.getId()), new EventId(entity.getEventId()), RiderId.of(entity.getRiderId()),
                items, entity.getAlertSentAt(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public ChecklistEntity toEntity(EventRiderChecklist checklist) {
        ChecklistEntity entity = ChecklistEntity.builder()
                .id(checklist.getId().value()).eventId(checklist.getEventId().value()).riderId(checklist.getRiderId().value())
                .alertSentAt(checklist.getAlertSentAt()).createdAt(checklist.getCreatedAt()).updatedAt(checklist.getUpdatedAt())
                .build();
        for (ChecklistEntry entry : checklist.getItems()) {
            entity.getItems().add(ChecklistEntryEntity.builder()
                    .entryId(entry.entryId()).checklist(entity).itemId(entry.itemId()).position(entity.getItems().size())
                    .category(entry.category()).description(entry.description()).quantity(entry.quantity()).required(entry.required())
                    .confirmed(entry.confirmed()).confirmedAt(entry.confirmedAt()).confirmedNotes(entry.confirmedNotes())
                    .build());
        }
        return entity;
    }
}
