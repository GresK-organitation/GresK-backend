package com.gresk.modules.show.infrastructure.persistence.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.gresk.modules.show.domain.model.ShowId;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.infrastructure.persistence.entity.ShowLogEntryEntity;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ShowLogEntryEntityMapper {

    private final JsonColumns json;

    public ShowLogEntry toDomain(ShowLogEntryEntity e) {
        List<String> attachments = json.readList(e.getAttachmentsJson(), new TypeReference<>() {});
        return new ShowLogEntry(e.getId(), new ShowId(e.getShowId()), e.getType(), e.getActor(), e.getOccurredAt(), e.getDescription(),
                e.getRelatedParty(), attachments.stream().map(AssetId::of).toList());
    }

    public ShowLogEntryEntity toEntity(ShowLogEntry entry) {
        return ShowLogEntryEntity.builder()
                .id(entry.id())
                .showId(entry.showId().value())
                .type(entry.type())
                .actor(entry.actor())
                .occurredAt(entry.occurredAt())
                .description(entry.description())
                .relatedParty(entry.relatedParty())
                .attachmentsJson(json.write(entry.attachments().stream().map(AssetId::value).toList()))
                .build();
    }
}
