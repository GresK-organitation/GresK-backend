package com.gresk.modules.rider.infrastructure.persistence.mapper;

import com.gresk.modules.rider.domain.model.AlertId;
import com.gresk.modules.rider.domain.model.RiderAlert;
import com.gresk.modules.rider.infrastructure.persistence.entity.RiderAlertEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.id.RiderId;
import org.springframework.stereotype.Component;

@Component
public class RiderAlertEntityMapper {

    public RiderAlert toDomain(RiderAlertEntity entity) {
        return RiderAlert.reconstitute(new AlertId(entity.getId()), PromoterId.of(entity.getPromoterId()), new EventId(entity.getEventId()),
                RiderId.of(entity.getRiderId()), entity.getMessage(), entity.isRead(), entity.getCreatedAt());
    }

    public RiderAlertEntity toEntity(RiderAlert alert) {
        return RiderAlertEntity.builder()
                .id(alert.getId().value()).promoterId(alert.getPromoterId().value()).eventId(alert.getEventId().value())
                .riderId(alert.getRiderId().value()).message(alert.getMessage()).read(alert.isRead()).createdAt(alert.getCreatedAt())
                .build();
    }
}
