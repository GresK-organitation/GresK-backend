package com.gresk.modules.ticket.infrastructure.web.mapper;

import com.gresk.modules.ticket.application.dto.EventAccessStats;
import com.gresk.modules.ticket.application.dto.EventSalesTimeline;
import com.gresk.modules.ticket.application.dto.PurchasedTicket;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.infrastructure.web.dto.EventAccessStatsResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.EventSalesTimelineResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.PurchaseTicketResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.TicketResponse;
import org.springframework.stereotype.Component;

@Component
public class TicketWebMapper {

    public TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(ticket.getId().value(), ticket.getEventId().value(), ticket.getStatus().name(), qrOf(ticket),
                ticket.getPurchasedAt(), ticket.getRefundDueAt() != null);
    }

    public PurchaseTicketResponse toResponse(PurchasedTicket purchased) {
        Ticket ticket = purchased.ticket();
        return new PurchaseTicketResponse(ticket.getId().value(), ticket.getEventId().value(), ticket.getStatus().name(), qrOf(ticket),
                ticket.getPurchasedAt(), purchased.paymentMode().name());
    }

    public EventSalesTimelineResponse toResponse(EventSalesTimeline timeline) {
        return new EventSalesTimelineResponse(timeline.eventId(), timeline.capacity(), timeline.totalSold(), timeline.unitPrice(),
                timeline.currency(), timeline.eventDate(),
                timeline.days().stream()
                        .map(day -> new EventSalesTimelineResponse.DayPoint(day.date(), day.sold(), day.cumulative())).toList(),
                timeline.revenue(),
                timeline.prices().stream()
                        .map(tier -> new EventSalesTimelineResponse.PriceTier(tier.price(), tier.firstSoldOn(), tier.sold(), tier.revenue()))
                        .toList());
    }

    public EventAccessStatsResponse toResponse(EventAccessStats stats) {
        return new EventAccessStatsResponse(stats.eventId(), stats.capacity(), stats.sold(), stats.scanned(), stats.now(),
                stats.slots().stream().map(slot -> new EventAccessStatsResponse.Slot(slot.from(), slot.count())).toList(),
                stats.recent().stream().map(scan -> new EventAccessStatsResponse.Scan(scan.ticketId(), scan.at())).toList());
    }

    private static String qrOf(Ticket ticket) {
        return ticket.getQrCode() != null ? ticket.getQrCode().value() : null;
    }
}
