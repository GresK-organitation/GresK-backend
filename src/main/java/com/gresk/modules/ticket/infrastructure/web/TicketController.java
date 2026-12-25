package com.gresk.modules.ticket.infrastructure.web;

import com.gresk.modules.ticket.application.command.ScanTicketCommand;
import com.gresk.modules.ticket.application.port.in.GetEventAccessStatsUseCase;
import com.gresk.modules.ticket.application.port.in.GetEventSalesTimelineUseCase;
import com.gresk.modules.ticket.application.port.in.GetTicketQrUseCase;
import com.gresk.modules.ticket.application.port.in.GetUserTicketsUseCase;
import com.gresk.modules.ticket.application.port.in.PurchaseTicketUseCase;
import com.gresk.modules.ticket.application.port.in.ScanTicketUseCase;
import com.gresk.modules.ticket.application.query.GetTicketQrQuery;
import com.gresk.modules.ticket.infrastructure.web.dto.EventAccessStatsResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.EventSalesTimelineResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.PurchaseTicketRequest;
import com.gresk.modules.ticket.infrastructure.web.dto.PurchaseTicketResponse;
import com.gresk.modules.ticket.infrastructure.web.dto.TicketResponse;
import com.gresk.modules.ticket.infrastructure.web.mapper.TicketWebMapper;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import com.gresk.shared.infrastructure.web.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Entradas", description = "Compra, QR, validación en la puerta y ventas de la promotora")
@RequiredArgsConstructor
public class TicketController {

    private final PurchaseTicketUseCase purchaseTicket;
    private final ScanTicketUseCase scanTicket;
    private final GetUserTicketsUseCase getUserTickets;
    private final GetTicketQrUseCase getTicketQr;
    private final GetEventSalesTimelineUseCase getSalesTimeline;
    private final GetEventAccessStatsUseCase getAccessStats;
    private final TicketWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping("/tickets")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Comprar una entrada")
    @ApiResponse(responseCode = "201", description = "Comprada; `Location` apunta a su QR")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "402", description = "El pago ha fallado; la plaza queda libre")
    @ApiResponse(responseCode = "403", description = "Está en venta anticipada y no la he canjeado")
    @ApiResponse(responseCode = "404", description = "No existe el evento")
    @ApiResponse(responseCode = "409", description = "Ya tiene entrada, o el evento no está a la venta, ha empezado o está agotado (ver `code`)")
    public ResponseEntity<PurchaseTicketResponse> purchase(@Valid @RequestBody PurchaseTicketRequest request) {
        PurchaseTicketResponse purchased = mapper.toResponse(purchaseTicket.execute(request.toCommand(security.currentUserId())));
        return ResponseEntity.created(URI.create("/api/v1/tickets/" + purchased.id() + "/qr")).body(purchased);
    }

    @GetMapping("/users/me/tickets")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mis entradas", description = "En cualquier estado, la última compra primero.")
    @ApiResponse(responseCode = "200", description = "Una página de entradas")
    public PageResponse<TicketResponse> listMine(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(getUserTickets.execute(security.currentUserId(), PageQuery.of(page, size)).map(mapper::toResponse));
    }

    @GetMapping(value = "/tickets/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "El QR de mi entrada, en PNG")
    @ApiResponse(responseCode = "200", description = "La imagen")
    @ApiResponse(responseCode = "404", description = "No existe o no es mía")
    @ApiResponse(responseCode = "409", description = "El pago no se ha completado")
    public byte[] getQr(@PathVariable UUID id) {
        return getTicketQr.execute(new GetTicketQrQuery(id, security.currentUserId()));
    }

    @PostMapping("/tickets/{id}/scan")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Validar una entrada en la puerta")
    @ApiResponse(responseCode = "200", description = "Vale: queda marcada como usada")
    @ApiResponse(responseCode = "404", description = "No existe, o su evento es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya usada, cancelada o sin pagar, o no es la hora: vale desde 6 horas antes del concierto hasta 8 después (ver `code`)")
    public TicketResponse scan(@PathVariable UUID id) {
        return mapper.toResponse(scanTicket.execute(new ScanTicketCommand(id, security.currentUserId())));
    }

    @GetMapping("/events/{eventId}/sales-timeline")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Ventas de mi evento, por día y por precio")
    @ApiResponse(responseCode = "200", description = "Las ventas y su acumulado")
    @ApiResponse(responseCode = "404", description = "El evento no existe o no es mío")
    public EventSalesTimelineResponse salesTimeline(@PathVariable UUID eventId) {
        return mapper.toResponse(getSalesTimeline.execute(eventId, security.currentUserId()));
    }

    @GetMapping("/events/{eventId}/access-stats")
    @PreAuthorize("hasRole('PROMOTER')")
    @Operation(summary = "Entrada de público en mi evento, en directo")
    @ApiResponse(responseCode = "200", description = "Vendidas, escaneadas, ritmo por cuartos de hora y últimos escaneos")
    @ApiResponse(responseCode = "404", description = "El evento no existe o no es mío")
    public EventAccessStatsResponse accessStats(@PathVariable UUID eventId) {
        return mapper.toResponse(getAccessStats.execute(eventId, security.currentUserId()));
    }
}
