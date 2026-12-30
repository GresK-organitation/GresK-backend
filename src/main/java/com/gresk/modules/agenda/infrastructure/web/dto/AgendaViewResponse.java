package com.gresk.modules.agenda.infrastructure.web.dto;

import com.gresk.modules.agenda.application.dto.AgendaItemType;
import com.gresk.modules.agenda.domain.model.valueobject.LinkedEntityType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AgendaViewResponse(List<Item> items) {

    @Schema(name = "AgendaViewItem")
    public record Item(
            @Schema(description = "De la entrada o del concierto. Las repeticiones de una serie comparten el de la serie") UUID id,
            @Schema(description = "`AGENDA` o `GRESK_EVENT`") String source,
            AgendaItemType type,
            String title,
            Instant startAt,
            Instant endAt,
            boolean allDay,
            boolean completed,
            String color,
            String label,
            @Schema(description = "Solo en conciertos, como `city`, `venue` y `soldPercentage`") String genre,
            String city,
            String venue,
            int soldPercentage,
            LinkedEntityType linkedEntityType,
            UUID linkedEntityId,
            UUID seriesId,
            Integer reminderMinutesBefore) {}
}
