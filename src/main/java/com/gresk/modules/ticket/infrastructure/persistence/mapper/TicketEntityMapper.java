package com.gresk.modules.ticket.infrastructure.persistence.mapper;

import com.gresk.modules.ticket.domain.model.*;
import com.gresk.modules.ticket.domain.model.QrCode;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.infrastructure.persistence.entity.TicketEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.TicketId;
import com.gresk.shared.domain.id.UserId;
import org.springframework.stereotype.Component;

@Component
public class TicketEntityMapper {

    public Ticket toDomain(TicketEntity entity) {
        return Ticket.reconstitute(
                new TicketId(entity.getId()),
                UserId.of(entity.getUserId()),
                new EventId(entity.getEventId()),
                entity.getQrCode() != null ? QrCode.of(entity.getQrCode()) : null,
                entity.getStatus(),
                entity.getPurchasedAt(),
                entity.getUsedAt(),
                entity.getPricePaid(),
                entity.getRefundDueAt()
        );
    }

    public TicketEntity toEntity(Ticket ticket) {
        return TicketEntity.builder()
                .id(ticket.getId().value())
                .userId(ticket.getUserId().value())
                .eventId(ticket.getEventId().value())
                .qrCode(ticket.getQrCode() != null ? ticket.getQrCode().value() : null)
                .status(ticket.getStatus())
                .purchasedAt(ticket.getPurchasedAt())
                .usedAt(ticket.getUsedAt())
                .pricePaid(ticket.getPricePaid())
                .refundDueAt(ticket.getRefundDueAt())
                .build();
    }
}
