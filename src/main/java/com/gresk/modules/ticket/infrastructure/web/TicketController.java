package com.gresk.modules.ticket.infrastructure.web;

import com.gresk.modules.ticket.application.usecase.GetEventAccessStatsUseCase;
import com.gresk.modules.ticket.application.usecase.GetEventSalesTimelineUseCase;
import com.gresk.modules.ticket.application.usecase.GetTicketQrQuery;
import com.gresk.modules.ticket.application.usecase.GetTicketQrUseCase;
import com.gresk.modules.ticket.application.usecase.GetUserTicketsQuery;
import com.gresk.modules.ticket.application.usecase.GetUserTicketsUseCase;
import com.gresk.modules.ticket.application.port.in.PurchaseTicketPort;
import com.gresk.modules.ticket.application.port.in.ScanTicketPort;
import com.gresk.modules.ticket.application.usecase.PurchaseTicketCommand;
import com.gresk.modules.ticket.application.usecase.PurchasedTicket;
import com.gresk.modules.ticket.application.usecase.ScanTicketCommand;
import com.gresk.modules.ticket.domain.model.Ticket;
import com.gresk.modules.ticket.infrastructure.web.dto.EventAccessStatsResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.EventSalesTimelineResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.PurchaseTicketRequest;
import com.gresk.modules.ticket.infrastructure.web.dto.PurchaseTicketResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.TicketResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Ticket purchase and retrieval endpoints")
public class TicketController {

    private final PurchaseTicketPort purchaseTicketPort;
    private final ScanTicketPort scanTicketPort;
    private final GetUserTicketsUseCase getUserTicketsUseCase;
    private final GetTicketQrUseCase getTicketQrUseCase;
    private final GetEventSalesTimelineUseCase getEventSalesTimelineUseCase;
    private final GetEventAccessStatsUseCase getEventAccessStatsUseCase;

    @PostMapping("/api/v1/tickets")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Purchase a ticket for an event")
    @ApiResponse(responseCode = "201", description = "Ticket purchased successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "402", description = "Payment failed; the seat is released")
    @ApiResponse(responseCode = "409", description = "Duplicate ticket, or event not on sale, already started or sold out (see code)")
    public ResponseEntity<PurchaseTicketResponse> purchase(
            @Valid @RequestBody PurchaseTicketRequest request,
            @AuthenticationPrincipal String userId) {
        PurchasedTicket purchased = purchaseTicketPort.execute(
                new PurchaseTicketCommand(userId, request.eventId(), request.recommendationId()));
        TicketResponse ticket = toResponse(purchased.ticket());
        return ResponseEntity.status(201).body(new PurchaseTicketResponse(ticket.id(), ticket.eventId(),
                ticket.status(), ticket.qrCode(), ticket.purchasedAt(), purchased.paymentMode().name()));
    }

    @GetMapping("/api/v1/users/me/tickets")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List authenticated user's tickets")
    @ApiResponse(responseCode = "200", description = "List of tickets")
    public ResponseEntity<List<TicketResponse>> listMyTickets(
            @AuthenticationPrincipal String userId) {
        List<TicketResponse> responses = getUserTicketsUseCase
                .execute(new GetUserTicketsQuery(userId))
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/api/v1/tickets/{id}/scan")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Scan a ticket at the venue door to mark it as used")
    @ApiResponse(responseCode = "200", description = "Ticket marked as used")
    @ApiResponse(responseCode = "403", description = "Promoter does not own the event for this ticket")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    @ApiResponse(responseCode = "409", description = "Ticket already used or cancelled")
    public ResponseEntity<TicketResponse> scan(
            @PathVariable String id,
            @AuthenticationPrincipal String promoterId) {
        Ticket ticket = scanTicketPort.execute(new ScanTicketCommand(id, promoterId));
        return ResponseEntity.ok(toResponse(ticket));
    }

    @GetMapping("/api/v1/tickets/{id}/qr")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get QR image for a ticket")
    @ApiResponse(responseCode = "200", description = "PNG image of the QR code")
    @ApiResponse(responseCode = "403", description = "User does not own this ticket")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    public ResponseEntity<byte[]> getQr(
            @PathVariable String id,
            @AuthenticationPrincipal String userId) {
        byte[] image = getTicketQrUseCase.execute(
                new GetTicketQrQuery(id, userId));
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(image);
    }

    @GetMapping("/api/v1/events/{eventId}/sales-timeline")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Daily ticket sales of an event owned by the authenticated promoter")
    @ApiResponse(responseCode = "200", description = "Sales per day with cumulative totals")
    @ApiResponse(responseCode = "403", description = "Promoter does not own the event")
    @ApiResponse(responseCode = "404", description = "Event not found")
    public ResponseEntity<EventSalesTimelineResponse> salesTimeline(
            @PathVariable String eventId,
            @AuthenticationPrincipal String promoterId) {
        var t = getEventSalesTimelineUseCase.execute(eventId, promoterId);
        return ResponseEntity.ok(new EventSalesTimelineResponse(
                t.eventId(), t.capacity(), t.totalSold(), t.unitPrice(), t.currency(),
                t.eventDate() != null ? t.eventDate().toString() : null,
                t.days().stream()
                        .map(d -> new EventSalesTimelineResponse.DayPoint(d.date().toString(), d.sold(), d.cumulative()))
                        .toList(),
                t.revenue(),
                t.prices().stream()
                        .map(p -> new EventSalesTimelineResponse.PriceTier(
                                p.price(), p.firstSoldOn().toString(), p.sold(), p.revenue()))
                        .toList()));
    }

    @GetMapping("/api/v1/events/{eventId}/access-stats")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Live door-access stats of an event owned by the authenticated promoter")
    @ApiResponse(responseCode = "200", description = "Sold, scanned, 15-minute flow and latest scans")
    @ApiResponse(responseCode = "403", description = "Promoter does not own the event")
    @ApiResponse(responseCode = "404", description = "Event not found")
    public ResponseEntity<EventAccessStatsResponse> accessStats(
            @PathVariable String eventId,
            @AuthenticationPrincipal String promoterId) {
        var a = getEventAccessStatsUseCase.execute(eventId, promoterId);
        return ResponseEntity.ok(new EventAccessStatsResponse(
                a.eventId(), a.capacity(), a.sold(), a.scanned(), a.now().toString(),
                a.slots().stream().map(x -> new EventAccessStatsResponse.Slot(x.from().toString(), x.count())).toList(),
                a.recent().stream().map(x -> new EventAccessStatsResponse.Scan(x.ticketId(), x.at().toString())).toList()));
    }

    private TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(
                ticket.getId().value().toString(),
                ticket.getEventId().value().toString(),
                ticket.getStatus().name(),
                ticket.getQrCode() != null ? ticket.getQrCode().value() : null,
                ticket.getPurchasedAt().toString()
        );
    }
}
