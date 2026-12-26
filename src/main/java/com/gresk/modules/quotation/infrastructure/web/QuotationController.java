package com.gresk.modules.quotation.infrastructure.web;

import com.gresk.modules.quotation.application.port.in.AssignSupplierUseCase;
import com.gresk.modules.quotation.application.port.in.ConfirmEventQuoteUseCase;
import com.gresk.modules.quotation.application.port.in.GenerateEventQuoteUseCase;
import com.gresk.modules.quotation.application.port.in.GetEventQuoteUseCase;
import com.gresk.modules.quotation.application.port.in.SuggestSuppliersUseCase;
import com.gresk.modules.quotation.infrastructure.web.dto.AssignSupplierRequest;
import com.gresk.modules.quotation.infrastructure.web.dto.EventQuoteResponse;
import com.gresk.modules.quotation.infrastructure.web.dto.GenerateEventQuoteRequest;
import com.gresk.modules.quotation.infrastructure.web.dto.SupplierSuggestionResponse;
import com.gresk.modules.quotation.infrastructure.web.mapper.QuotationWebMapper;
import com.gresk.shared.infrastructure.security.SecurityContextService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events/{eventId}/quote")
@PreAuthorize("hasRole('PROMOTER')")
@Tag(name = "Cotizaciones", description = "Lo que va a costar montar un concierto, a partir del rider y los proveedores")
@RequiredArgsConstructor
public class QuotationController {

    private final GenerateEventQuoteUseCase generateQuote;
    private final GetEventQuoteUseCase getQuote;
    private final SuggestSuppliersUseCase suggestSuppliers;
    private final AssignSupplierUseCase assignSupplier;
    private final ConfirmEventQuoteUseCase confirmQuote;
    private final QuotationWebMapper mapper;
    private final SecurityContextService security;

    @PostMapping
    @Operation(summary = "Cotizar un concierto",
            description = "Una línea por cada ítem del último rider listo del cabeza de cartel, sin proveedor: lo eliges tú.")
    @ApiResponse(responseCode = "201", description = "La cotización, en borrador, con su dirección en `Location`")
    @ApiResponse(responseCode = "400", description = "Moneda no válida")
    @ApiResponse(responseCode = "404", description = "El concierto no existe o es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya tiene una")
    @ApiResponse(responseCode = "422", description = "El concierto no tiene artista")
    public ResponseEntity<EventQuoteResponse> generate(@PathVariable UUID eventId, @Valid @RequestBody GenerateEventQuoteRequest request) {
        EventQuoteResponse quote = mapper.toResponse(generateQuote.execute(eventId, security.currentUserId(), request.currency()));
        return ResponseEntity.created(URI.create("/api/v1/events/" + eventId + "/quote")).body(quote);
    }

    @GetMapping
    @Operation(summary = "La cotización de un concierto")
    @ApiResponse(responseCode = "200", description = "La cotización, con sus líneas en el orden del rider")
    @ApiResponse(responseCode = "404", description = "No tiene, o el concierto es de otra promotora")
    public EventQuoteResponse get(@PathVariable UUID eventId) {
        return mapper.toResponse(getQuote.execute(eventId, security.currentUserId()));
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Proveedores sugeridos para lo que falta",
            description = "El precio más barato de la categoría entre mis proveedores activos, solo para las líneas sin proveedor de un borrador.")
    @ApiResponse(responseCode = "200", description = "Una por línea; las que no tienen ningún precio en esa moneda no salen")
    @ApiResponse(responseCode = "404", description = "No tiene cotización, o el concierto es de otra promotora")
    public List<SupplierSuggestionResponse> suggestions(@PathVariable UUID eventId) {
        return suggestSuppliers.execute(eventId, security.currentUserId()).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/lines/{lineId}/supplier")
    @Operation(summary = "Elegir quién pone una línea", description = "Copia el precio de ahora: si luego cambia el catálogo, la cotización no.")
    @ApiResponse(responseCode = "200", description = "La cotización, con el total actualizado")
    @ApiResponse(responseCode = "404", description = "La cotización, la línea, el proveedor o su precio no existen o son de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya está confirmada, u otra petición la ha cambiado a la vez")
    @ApiResponse(responseCode = "422", description = "El proveedor está de baja o su precio está en otra moneda")
    public EventQuoteResponse assignSupplier(@PathVariable UUID eventId, @PathVariable UUID lineId, @Valid @RequestBody AssignSupplierRequest request) {
        return mapper.toResponse(assignSupplier.execute(eventId, security.currentUserId(), lineId, request.supplierId(), request.catalogItemId()));
    }

    @PostMapping("/confirm")
    @Operation(summary = "Confirmar la cotización", description = "Ya no se puede cambiar.")
    @ApiResponse(responseCode = "200", description = "La cotización confirmada")
    @ApiResponse(responseCode = "404", description = "No tiene, o el concierto es de otra promotora")
    @ApiResponse(responseCode = "409", description = "Ya estaba confirmada")
    public EventQuoteResponse confirm(@PathVariable UUID eventId) {
        return mapper.toResponse(confirmQuote.execute(eventId, security.currentUserId()));
    }
}
